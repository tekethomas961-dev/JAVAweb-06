package com.example.stock.service;

import com.example.stock.dto.OutboundStatistics;
import com.example.stock.mapper.ReportMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportMapper reportMapper;

    public List<OutboundStatistics> findOutboundStatistics(String categoryName,
                                                           String productName,
                                                           String startTime,
                                                           String endTime,
                                                           String operator) {
        return reportMapper.findOutboundStatistics(categoryName, productName, startTime, endTime, operator);
    }
}
