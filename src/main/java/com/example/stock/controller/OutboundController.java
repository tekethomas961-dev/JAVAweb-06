package com.example.stock.controller;

import com.example.stock.dto.OutboundRequest;
import com.example.stock.entity.OutboundRecord;
import com.example.stock.service.OutboundService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class OutboundController {

    private final OutboundService outboundService;

    @PostMapping("/outbound")
    public OutboundRecord outbound(@RequestBody OutboundRequest request) {
        return outboundService.outboundProduct(request);
    }

    @GetMapping("/records")
    public List<OutboundRecord> records(@RequestParam(required = false) String startTime,
                                        @RequestParam(required = false) String endTime,
                                        @RequestParam(required = false) Integer productId) {
        return outboundService.findRecordsByTimeRange(startTime, endTime, productId);
    }
}
