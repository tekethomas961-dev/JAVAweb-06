# 商品库存管理系统

这是按《联表查询与动态SQL》课后作业实现的 Spring Boot + MyBatis 项目，核心覆盖商品分类、商品库存、出库记录、注解式联表查询、动态 SQL、多环境配置、Druid 连接池、事务回滚和测试。

## 技术栈

- Spring Boot 3.2.5
- MyBatis Spring Boot Starter 3.0.3
- MySQL 8
- Druid 1.2.23
- Lombok
- JUnit 5 + H2 测试库

## 数据库表结构与关系

初始化脚本在 [sql/init.sql](C:/Users/13342/Documents/jw-6/sql/init.sql:1)。

- `category`：商品分类表，字段为 `id`、`name`、`description`。
- `product`：商品表，字段为 `id`、`name`、`stock`、`category_id`，通过 `category_id` 关联 `category.id`。
- `outbound_record`：出库记录表，字段为 `id`、`product_id`、`quantity`、`out_time`、`operator`，通过 `product_id` 关联 `product.id`。

```sql
CREATE TABLE category (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    description VARCHAR(200)
);

CREATE TABLE product (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    stock INT NOT NULL,
    category_id INT,
    FOREIGN KEY (category_id) REFERENCES category(id)
);

CREATE TABLE outbound_record (
    id INT PRIMARY KEY AUTO_INCREMENT,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    out_time DATETIME NOT NULL,
    operator VARCHAR(50),
    FOREIGN KEY (product_id) REFERENCES product(id)
);
```

## 运行方式

1. 在 MySQL 中执行 [sql/init.sql](C:/Users/13342/Documents/jw-6/sql/init.sql:1)。
2. 修改 [application-dev.yaml](C:/Users/13342/Documents/jw-6/src/main/resources/application-dev.yaml:1) 中的数据库账号密码。
3. 启动项目：

```bash
mvn spring-boot:run
```

生产环境切换：

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

## REST 接口

查询商品详情、分类和出库记录：

```http
GET /products/1/detail
```

动态查询商品：

```http
GET /products/search?name=可&minStock=50&maxStock=100&categoryId=1
```

出库操作：

```http
POST /outbound
Content-Type: application/json

{
  "productId": 1,
  "quantity": 5,
  "operator": "张三"
}
```

出库记录动态时间段查询：

```http
GET /records?startTime=2025-04-01 00:00:00&endTime=2025-04-30 23:59:59&productId=1
```

扩展挑战 A，高级出库统计：

```http
GET /reports/outbound-statistics?categoryName=饮料&productName=可&operator=张
```

返回示例：

```json
[
  {
    "productName": "可乐",
    "totalOutQuantity": 10,
    "outCount": 1,
    "lastOutTime": "2025-04-01 10:00:00"
  }
]
```

## 联表查询实现

一对一：`ProductMapper.findProductWithCategoryById` 使用 `@Results` + `@One`，把 `product.category_id` 映射到 `Product.category`。

```java
@Result(column = "category_id", property = "category",
        one = @One(select = "com.example.stock.mapper.CategoryMapper.findById", fetchType = FetchType.EAGER))
```

完整代码见 [ProductMapper.java](C:/Users/13342/Documents/jw-6/src/main/java/com/example/stock/mapper/ProductMapper.java:55)。

一对多：`ProductMapper.findProductWithOutboundRecords` 使用 `@Results` + `@Many`，把 `product.id` 映射到 `Product.outboundRecords`。

```java
@Result(column = "id", property = "outboundRecords",
        many = @Many(select = "com.example.stock.mapper.OutboundRecordMapper.findByProductId", fetchType = FetchType.EAGER))
```

完整代码见 [ProductMapper.java](C:/Users/13342/Documents/jw-6/src/main/java/com/example/stock/mapper/ProductMapper.java:69)。

## 动态 SQL

`ProductMapper.searchProducts` 使用 `<script>`、`<where>`、`<if>` 支持商品名称、库存范围、分类 ID 的任意组合。

```java
@Select({
        "<script>",
        "SELECT id, name, stock, category_id",
        "FROM product",
        "<where>",
        "  <if test=\"name != null and name != ''\">",
        "    AND name LIKE CONCAT('%', #{name}, '%')",
        "  </if>",
        "  <if test=\"minStock != null\">",
        "    AND stock &gt;= #{minStock}",
        "  </if>",
        "  <if test=\"maxStock != null\">",
        "    AND stock &lt;= #{maxStock}",
        "  </if>",
        "  <if test=\"categoryId != null\">",
        "    AND category_id = #{categoryId}",
        "  </if>",
        "</where>",
        "ORDER BY id",
        "</script>"
})
```

测试中覆盖了 3 种组合：

- `name = "可"`
- `minStock = 60, maxStock = 100`
- `maxStock = 80, categoryId = 1`

测试代码见 [StockManagementApplicationTests.java](C:/Users/13342/Documents/jw-6/src/test/java/com/example/stock/StockManagementApplicationTests.java:24)。

## 事务回滚验证

出库业务在 [OutboundService.java](C:/Users/13342/Documents/jw-6/src/main/java/com/example/stock/service/OutboundService.java:24) 使用 `@Transactional`。

业务流程：

1. 查询商品并检查库存。
2. 调用 `productMapper.decreaseStock` 扣减库存。
3. 调用 `outboundRecordMapper.insert` 插入出库记录。
4. 任一步抛出运行时异常时整体回滚。

测试方法 `outboundProductRollsBackStockWhenRecordInsertFails` 会传入超过 `operator VARCHAR(50)` 长度的操作人，触发插入失败，然后断言库存没有减少。测试代码见 [StockManagementApplicationTests.java](C:/Users/13342/Documents/jw-6/src/test/java/com/example/stock/StockManagementApplicationTests.java:58)。

运行测试：

```bash
mvn test
```

## 多环境配置

主配置文件 [application.yaml](C:/Users/13342/Documents/jw-6/src/main/resources/application.yaml:1) 激活开发环境：

```yaml
spring:
  profiles:
    active: dev
```

开发环境数据库连接在 [application-dev.yaml](C:/Users/13342/Documents/jw-6/src/main/resources/application-dev.yaml:1)，生产环境连接在 [application-prod.yaml](C:/Users/13342/Documents/jw-6/src/main/resources/application-prod.yaml:1)，测试环境使用 H2，配置在 [application-test.yaml](C:/Users/13342/Documents/jw-6/src/test/resources/application-test.yaml:1)。

## Druid 连接池

项目通过 [DruidConfig.java](C:/Users/13342/Documents/jw-6/src/main/java/com/example/stock/config/DruidConfig.java:1) 注册 `DruidDataSource`，并使用 `@ConfigurationProperties(prefix = "spring.datasource.druid")` 读取多环境配置中的连接池参数。

## SQL 日志

[application.yaml](C:/Users/13342/Documents/jw-6/src/main/resources/application.yaml:7) 已配置 MyBatis SQL 日志：

```yaml
logging:
  level:
    com.example.stock.mapper: DEBUG
    org.mybatis: DEBUG
```

运行接口或测试时，可以在控制台观察动态 SQL 是否按条件拼接。

## 扩展挑战 A

已实现多表动态 SQL 联查接口：

```http
GET /reports/outbound-statistics
```

支持条件：

- `categoryName`：分类名称模糊查询
- `productName`：商品名称模糊查询
- `startTime`、`endTime`：出库时间区间
- `operator`：操作人模糊查询

Mapper 代码见 [ReportMapper.java](C:/Users/13342/Documents/jw-6/src/main/java/com/example/stock/mapper/ReportMapper.java:13)，使用 `product`、`category`、`outbound_record` 三表 JOIN，并按商品统计 `totalOutQuantity`、`outCount`、`lastOutTime`。
