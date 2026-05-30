package com.example.stock.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    private Integer id;
    private String name;
    private Integer stock;
    private Integer categoryId;
    private Category category;
    private List<OutboundRecord> outboundRecords;
}
