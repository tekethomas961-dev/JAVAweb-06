package com.example.stock.controller;

import com.example.stock.dto.OutboundStatistics;
import com.example.stock.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/outbound-statistics")
    public List<OutboundStatistics> outboundStatistics(@RequestParam(required = false) String categoryName,
                                                       @RequestParam(required = false) String productName,
                                                       @RequestParam(required = false) String startTime,
                                                       @RequestParam(required = false) String endTime,
                                                       @RequestParam(required = false) String operator) {
        return reportService.findOutboundStatistics(categoryName, productName, startTime, endTime, operator);
    }
}
