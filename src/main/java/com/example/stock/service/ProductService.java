package com.example.stock.service;

import com.example.stock.entity.Product;
import com.example.stock.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductMapper productMapper;

    public Product getProductDetailWithRecords(Integer id) {
        Product product = productMapper.findProductWithOutboundRecords(id);
        if (product == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + id);
        }
        return product;
    }

    public List<Product> searchProductsByCondition(String name, Integer minStock, Integer maxStock, Integer categoryId) {
        return productMapper.searchProducts(name, minStock, maxStock, categoryId);
    }
}
