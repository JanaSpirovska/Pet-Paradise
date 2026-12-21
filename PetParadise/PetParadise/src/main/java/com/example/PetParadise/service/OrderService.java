package com.example.PetParadise.service;

import com.example.PetParadise.entity.Customer;
import com.example.PetParadise.entity.Order;
import com.example.PetParadise.entity.OrderItem;
import com.example.PetParadise.entity.Product;
<<<<<<< HEAD
import com.example.PetParadise.enums.ProductStatus;
=======
>>>>>>> f2a993b (Added health report feature as well as new species and meet and greet bookings)
import com.example.PetParadise.enums.ShippingStatus;
import com.example.PetParadise.exception.ResourceNotFoundException;
import com.example.PetParadise.repository.OrderRepository;
import com.example.PetParadise.repository.ProductRepository;
import com.example.PetParadise.repository.CustomerRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AuditLogService auditLogService;

    // Fetch all orders with pagination
    public Page<Order> getAllOrders(Pageable pageable) {
        return orderRepository.findByDeletedAtIsNull(pageable);
    }

    // Fetch order by ID
    public Order getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found!"));

        if (order.getDeletedAt() != null) {
            throw new ResourceNotFoundException("Order is deleted!");
        }
        return order;
    }

    // Create new order
    @Transactional
    public Order createOrder(Long userId, Map<Long, Integer> productQuantities) {
<<<<<<< HEAD
        if (productQuantities == null || productQuantities.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one product");
        }

=======
>>>>>>> f2a993b (Added health report feature as well as new species and meet and greet bookings)
        Customer customer = customerRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        Order order = new Order();
        order.setCustomer(customer);
        order.setOrderDate(LocalDateTime.now());

        List<OrderItem> orderItems = new ArrayList<>();

        for (Map.Entry<Long, Integer> entry : productQuantities.entrySet()) {
            Long productId = entry.getKey();
            Integer quantity = entry.getValue();

<<<<<<< HEAD
            if (quantity == null || quantity <= 0) {
                throw new IllegalArgumentException("Quantity must be greater than 0");
            }

            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Product with ID " + productId + " not found"));

            if (product.getQuantity() < quantity) {
                throw new IllegalStateException("Not enough stock for " + product.getName());
            }

            int newQuantity = product.getQuantity() - quantity;
            product.setQuantity(newQuantity);
            if (newQuantity == 0) {
                product.setProductStatus(ProductStatus.OUT_OF_STOCK);
            }
            productRepository.save(product);

=======
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Product with ID " + productId + " not found"));

>>>>>>> f2a993b (Added health report feature as well as new species and meet and greet bookings)
            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(quantity);
            orderItem.setOrder(order);

            orderItems.add(orderItem);

            // Log each product purchase
            auditLogService.log("PURCHASE", "ORDER_ITEM", productId);
        }

        order.setOrderItems(orderItems);

        // Save order (cascade saves order items)
        Order savedOrder = orderRepository.save(order);

        // Log order creation
        auditLogService.log("CREATE", "ORDER", savedOrder.getId());

        return savedOrder;
    }

    // Update existing order
    @Transactional
    public Order updateOrder(Long id, Order updatedOrder) {
        Order existingOrder = getOrderById(id);

        if (updatedOrder.getCustomer() != null && updatedOrder.getCustomer().getId() != null) {
            Customer customer = customerRepository.findById(updatedOrder.getCustomer().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Customer not found!"));
            existingOrder.setCustomer(customer);
        } else {
            existingOrder.setCustomer(null);
        }

        if (updatedOrder.getOrderDate() != null) {
            existingOrder.setOrderDate(updatedOrder.getOrderDate());
        }

        if (updatedOrder.getShippingStatus() != null) {
            existingOrder.setShippingStatus(updatedOrder.getShippingStatus());
        }

        Order savedOrder = orderRepository.save(existingOrder);

        // Log update
        auditLogService.log("UPDATE", "ORDER", savedOrder.getId());

        return savedOrder;
    }

    // Soft delete an order
    public void deleteOrder(Long id) {
        Order order = getOrderById(id);
        order.setDeletedAt(LocalDateTime.now());
        orderRepository.save(order);

        // Log deletion
        auditLogService.log("DELETE", "ORDER", order.getId());
    }

    // Ship an order
    @Transactional
    public Order shipOrder(Long id) {
        Order order = getOrderById(id);
        order.setShippingStatus(ShippingStatus.SHIPPED);
        Order savedOrder = orderRepository.save(order);

        // Log shipping
        auditLogService.log("SHIP", "ORDER", savedOrder.getId());

        return savedOrder;
    }

    // Fetch orders by customer
    public Page<Order> getOrdersByCustomer(Long customerId, Pageable pageable) {
<<<<<<< HEAD
        return orderRepository.findByCustomer_IdAndDeletedAtIsNull(customerId, pageable);
=======
        return orderRepository.findByCustomerIdAndDeletedAtIsNull(customerId, pageable);
>>>>>>> f2a993b (Added health report feature as well as new species and meet and greet bookings)
    }
}