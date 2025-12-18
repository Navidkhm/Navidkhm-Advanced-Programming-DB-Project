package com.example.onlineorder.repository;


import java.math.BigDecimal;
import java.time.LocalDate;

public interface DailyRevenueRow {
    LocalDate getDay();
    BigDecimal getRevenue();
}
