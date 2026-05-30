package com.example.stock.mapper;

import com.example.stock.entity.Product;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Many;
import org.apache.ibatis.annotations.One;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.mapping.FetchType;

import java.util.List;

@Mapper
public interface ProductMapper {

    @Select("SELECT id, name, stock, category_id FROM product ORDER BY id")
    List<Product> findAll();

    @Select("SELECT id, name, stock, category_id FROM product WHERE id = #{id}")
    Product findById(@Param("id") Integer id);

    @Insert("""
            INSERT INTO product(name, stock, category_id)
            VALUES(#{name}, #{stock}, #{categoryId})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Product product);

    @Update("""
            UPDATE product
            SET name = #{name}, stock = #{stock}, category_id = #{categoryId}
            WHERE id = #{id}
            """)
    int update(Product product);

    @Delete("DELETE FROM product WHERE id = #{id}")
    int deleteById(@Param("id") Integer id);

    @Update("UPDATE product SET stock = #{stock} WHERE id = #{id}")
    int updateStock(@Param("id") Integer id, @Param("stock") Integer stock);

    @Update("""
            UPDATE product
            SET stock = stock - #{quantity}
            WHERE id = #{productId} AND stock >= #{quantity}
            """)
    int decreaseStock(@Param("productId") Integer productId, @Param("quantity") Integer quantity);

    @Select("SELECT id, name, stock, category_id FROM product WHERE id = #{id}")
    @Results(id = "productCategoryMap", value = {
            @Result(id = true, column = "id", property = "id"),
            @Result(column = "name", property = "name"),
            @Result(column = "stock", property = "stock"),
            @Result(column = "category_id", property = "categoryId"),
            @Result(column = "category_id", property = "category",
                    one = @One(select = "com.example.stock.mapper.CategoryMapper.findById", fetchType = FetchType.EAGER))
    })
    Product findProductWithCategoryById(@Param("id") Integer id);

    @Select("SELECT id, name, stock, category_id FROM product WHERE id = #{id}")
    @Results(id = "productDetailMap", value = {
            @Result(id = true, column = "id", property = "id"),
            @Result(column = "name", property = "name"),
            @Result(column = "stock", property = "stock"),
            @Result(column = "category_id", property = "categoryId"),
            @Result(column = "category_id", property = "category",
                    one = @One(select = "com.example.stock.mapper.CategoryMapper.findById", fetchType = FetchType.EAGER)),
            @Result(column = "id", property = "outboundRecords",
                    many = @Many(select = "com.example.stock.mapper.OutboundRecordMapper.findByProductId", fetchType = FetchType.EAGER))
    })
    Product findProductWithOutboundRecords(@Param("id") Integer id);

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
    List<Product> searchProducts(@Param("name") String name,
                                 @Param("minStock") Integer minStock,
                                 @Param("maxStock") Integer maxStock,
                                 @Param("categoryId") Integer categoryId);
}
