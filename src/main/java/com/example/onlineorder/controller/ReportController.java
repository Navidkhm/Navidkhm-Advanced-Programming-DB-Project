package com.example.onlineorder.controller;

import com.example.onlineorder.service.ReportService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/reports")
public class ReportController {

    private final ReportService service;

    public ReportController(ReportService service) {
        this.service = service;
    }

    @GetMapping("/top-products")
    public List<Map<String, Object>> topProducts(
            @RequestParam(defaultValue = "quantity") String type,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return service.topProducts(type, limit);
    }

    @GetMapping("/revenue-by-day")
    public List<Map<String, Object>> revenueByDay(
            @RequestParam LocalDate from,
            @RequestParam LocalDate to
    ) {
        return service.revenueByDay(from, to);
    }
}
