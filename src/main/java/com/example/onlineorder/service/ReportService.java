package com.example.onlineorder.service;

import com.example.onlineorder.repository.ReportRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {

    private final ReportRepository repository;

    public ReportService(ReportRepository repository) {
        this.repository = repository;
    }

    public List<Map<String, Object>> topProducts(String type, int limit) {
        List<Map<String, Object>> result =
                "revenue".equalsIgnoreCase(type)
                        ? repository.topProductsByRevenue()
                        : repository.topProductsByQuantity();

        if (limit <= 0 || limit >= result.size()) return result;
        return result.subList(0, limit);
    }

    public List<Map<String, Object>> revenueByDay(LocalDate from, LocalDate to) {
        return repository.revenueByDay(from, to);
    }
}
