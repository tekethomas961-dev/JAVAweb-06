package com.example.stock.service;

import com.example.stock.dto.OutboundRequest;
import com.example.stock.entity.OutboundRecord;
import com.example.stock.entity.Product;
import com.example.stock.mapper.OutboundRecordMapper;
import com.example.stock.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OutboundService {

    private final ProductMapper productMapper;
    private final OutboundRecordMapper outboundRecordMapper;

    @Transactional
    public OutboundRecord outboundProduct(OutboundRequest request) {
        if (request.getProductId() == null) {
            throw new IllegalArgumentException("productId is required");
        }
        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new IllegalArgumentException("quantity must be greater than 0");
        }

        Product product = productMapper.findById(request.getProductId());
        if (product == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + request.getProductId());
        }
        if (product.getStock() < request.getQuantity()) {
            throw new IllegalArgumentException("insufficient stock");
        }

        int updated = productMapper.decreaseStock(request.getProductId(), request.getQuantity());
        if (updated != 1) {
            throw new IllegalStateException("stock changed, please retry");
        }

        OutboundRecord record = new OutboundRecord();
        record.setProductId(request.getProductId());
        record.setQuantity(request.getQuantity());
        record.setOperator(request.getOperator());
        record.setOutTime(LocalDateTime.now());
        outboundRecordMapper.insert(record);
        return record;
    }

    public List<OutboundRecord> findRecordsByTimeRange(String startTime, String endTime, Integer productId) {
        return outboundRecordMapper.findRecordsByTimeRange(startTime, endTime, productId);
    }
}
