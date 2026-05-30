package com.example.stock.dto;

import lombok.Data;

@Data
public class OutboundRequest {

    private Integer productId;
    private Integer quantity;
    private String operator;
}
