package com.example.onlineorder.service;

import com.example.onlineorder.entity.Order;
import com.example.onlineorder.entity.OrderItem;
import com.example.onlineorder.entity.Product;
import com.example.onlineorder.exception.NotFoundException;
import com.example.onlineorder.repository.OrderRepository;
import com.example.onlineorder.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    public Order getOrderById(Integer id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found with id " + id));
    }

    @Transactional
    public Order createOrder(Order order) {

        if (order.getOrderDatetime() == null) {
            order.setOrderDatetime(LocalDateTime.now());
        }

        BigDecimal total = BigDecimal.ZERO;
        int totalQty = 0;

        for (OrderItem item : order.getItems()) {
            if (item.getQuantity() == null || item.getQuantity() <= 0) {
                throw new IllegalArgumentException("Quantity must be a number greater than 0");
            }

            if (item.getProduct() == null || item.getProduct().getProductId() == null) {
                throw new IllegalArgumentException("Each item must include productId");
            }

            Product product = productRepository.findById(item.getProduct().getProductId())
                    .orElseThrow(() -> new NotFoundException(
                            "Product not found with id " + item.getProduct().getProductId()
                    ));

            item.setProduct(product);
            item.setOrder(order);

            if (item.getUnitPrice() == null) {
                item.setUnitPrice(product.getBasePrice());
            }

            total = total.add(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            totalQty += item.getQuantity();
        }

        order.setOrderTotal(total);
        order.setTotalProducts(totalQty);

        return orderRepository.save(order);
    }

    public void deleteOrder(Integer id) {
        if (!orderRepository.existsById(id)) {
            throw new NotFoundException("Order not found with id " + id);
        }
        orderRepository.deleteById(id);
    }

    public Order updateStatus(Integer orderId, String value) {
        Order order = getOrderById(orderId);

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("status value cannot be empty");
        }


        String v = value.trim();
        if (!v.equalsIgnoreCase("Pending")
                && !v.equalsIgnoreCase("Completed")
                && !v.equalsIgnoreCase("Cancelled")) {
            throw new IllegalArgumentException("status must be Pending, Completed, or Cancelled");
        }

       
        if (v.equalsIgnoreCase("Pending")) v = "Pending";
        if (v.equalsIgnoreCase("Completed")) v = "Completed";
        if (v.equalsIgnoreCase("Cancelled")) v = "Cancelled";

        order.setStatus(v);
        return orderRepository.save(order);
    }

}
