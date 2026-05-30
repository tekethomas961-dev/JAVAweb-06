package com.example.stock.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OutboundStatistics {

    private String productName;
    private Integer totalOutQuantity;
    private Integer outCount;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastOutTime;
}
