package com.example.PetParadise.controller;

import com.example.PetParadise.entity.Order;
import com.example.PetParadise.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    // Place a new order with customerId and product quantities
    @PostMapping
    public ResponseEntity<Order> placeOrder(@RequestParam("customerId") Long customerId,
                                            @RequestBody Map<Long, Integer> productQuantities) {
        // The request body should contain product IDs and quantities
        Order savedOrder = orderService.createOrder(customerId, productQuantities);
        return new ResponseEntity<>(savedOrder, HttpStatus.CREATED);
    }

    // Get all orders with pagination
    @GetMapping
    public ResponseEntity<Page<Order>> getAllOrders(Pageable pageable) {
        if (pageable.getPageSize() > 100) {
            pageable = Pageable.ofSize(100).withPage(pageable.getPageNumber());
        }
        return ResponseEntity.ok(orderService.getAllOrders(pageable));
    }

    // Update an order
    @PutMapping("/{id}")
    public ResponseEntity<Order> updateOrder(@PathVariable Long id, @Valid @RequestBody Order updatedOrder) {
        Order editedOrder = orderService.updateOrder(id, updatedOrder);
        return ResponseEntity.ok(editedOrder);
    }

    // Ship an order
    @PutMapping("/{id}/ship")
    public ResponseEntity<Order> shipOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.shipOrder(id));
    }

    // Optional: get orders by customer
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<Page<Order>> getOrdersByCustomer(@PathVariable Long customerId, Pageable pageable) {
        if (pageable.getPageSize() > 100) {
            pageable = Pageable.ofSize(100).withPage(pageable.getPageNumber());
        }
        return ResponseEntity.ok(orderService.getOrdersByCustomer(customerId, pageable));
    }
}