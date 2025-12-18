package com.example.onlineorder.repository;

import com.example.onlineorder.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ReportRepository extends JpaRepository<OrderItem, Long> {

    @Query(value = """
        SELECT p.name AS name,
               SUM(oi.quantity) AS qtySold,
               SUM(oi.quantity * oi.unit_price) AS revenue
        FROM order_items oi
        JOIN products p ON p.product_id = oi.product_id
        GROUP BY p.product_id, p.name
        ORDER BY qtySold DESC
        """, nativeQuery = true)
    List<Map<String, Object>> topProductsByQuantity();

    @Query(value = """
        SELECT p.name AS name,
               SUM(oi.quantity) AS qtySold,
               SUM(oi.quantity * oi.unit_price) AS revenue
        FROM order_items oi
        JOIN products p ON p.product_id = oi.product_id
        GROUP BY p.product_id, p.name
        ORDER BY revenue DESC
        """, nativeQuery = true)
    List<Map<String, Object>> topProductsByRevenue();

    @Query(value = """
        SELECT DATE(o.order_datetime) AS day,
               SUM(o.order_total) AS revenue
        FROM orders o
        WHERE DATE(o.order_datetime) BETWEEN :fromDate AND :toDate
        GROUP BY DATE(o.order_datetime)
        ORDER BY day
        """, nativeQuery = true)
    List<Map<String, Object>> revenueByDay(
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );
}
