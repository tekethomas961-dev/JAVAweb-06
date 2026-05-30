package com.example.stock;

import com.example.stock.dto.OutboundRequest;
import com.example.stock.entity.Product;
import com.example.stock.mapper.ProductMapper;
import com.example.stock.service.OutboundService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Sql(scripts = {"/schema-test.sql", "/data-test.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class StockManagementApplicationTests {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private OutboundService outboundService;

    @Test
    void searchProductsSupportsMultipleDynamicConditions() {
        List<Product> byName = productMapper.searchProducts("可", null, null, null);
        assertThat(byName).extracting(Product::getName).containsExactly("可乐");

        List<Product> byStockRange = productMapper.searchProducts(null, 60, 100, null);
        assertThat(byStockRange).extracting(Product::getName).containsExactly("可乐", "雪碧");

        List<Product> byCategoryAndMaxStock = productMapper.searchProducts(null, null, 80, 1);
        assertThat(byCategoryAndMaxStock).extracting(Product::getName).containsExactly("雪碧");
    }

    @Test
    void findProductWithCategoryByIdLoadsCategoryObject() {
        Product product = productMapper.findProductWithCategoryById(1);

        assertThat(product).isNotNull();
        assertThat(product.getCategory()).isNotNull();
        assertThat(product.getCategory().getName()).isEqualTo("饮料");
    }

    @Test
    void findProductWithOutboundRecordsLoadsRecordList() {
        Product product = productMapper.findProductWithOutboundRecords(1);

        assertThat(product).isNotNull();
        assertThat(product.getCategory()).isNotNull();
        assertThat(product.getOutboundRecords()).hasSize(2);
        assertThat(product.getOutboundRecords()).extracting("operator").contains("张三", "李四");
    }

    @Test
    void outboundProductRollsBackStockWhenRecordInsertFails() {
        Product before = productMapper.findById(1);

        OutboundRequest request = new OutboundRequest();
        request.setProductId(1);
        request.setQuantity(5);
        request.setOperator("A".repeat(60));

        assertThatThrownBy(() -> outboundService.outboundProduct(request))
                .isInstanceOf(RuntimeException.class);

        Product after = productMapper.findById(1);
        assertThat(after.getStock()).isEqualTo(before.getStock());
    }
}
