package com.example.stock.controller;

import com.example.stock.entity.Product;
import com.example.stock.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/{id}/detail")
    public Product detail(@PathVariable Integer id) {
        return productService.getProductDetailWithRecords(id);
    }

    @GetMapping("/search")
    public List<Product> search(@RequestParam(required = false) String name,
                                @RequestParam(required = false) Integer minStock,
                                @RequestParam(required = false) Integer maxStock,
                                @RequestParam(required = false) Integer categoryId) {
        return productService.searchProductsByCondition(name, minStock, maxStock, categoryId);
    }
}
