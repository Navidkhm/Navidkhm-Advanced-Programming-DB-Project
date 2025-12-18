package com.example.onlineorder.controller;

import com.example.onlineorder.entity.Order;
import com.example.onlineorder.service.OrderService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public Order getOrder(@PathVariable Integer id) {
        return service.getOrderById(id);
    }

    @PostMapping
    public Order createOrder(@RequestBody Order order) {
        return service.createOrder(order);
    }

    @DeleteMapping("/{id}")
    public void deleteOrder(@PathVariable Integer id) {
        service.deleteOrder(id);
    }

    @PatchMapping("/{id}/status")
    public Order updateStatus(@PathVariable Integer id, @RequestParam String value) {
        return service.updateStatus(id, value);
    }

}
