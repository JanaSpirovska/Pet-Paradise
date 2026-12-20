// Create new order
@Transactional
public Order createOrder(Long userId, Map<Long, Integer> productQuantities) {
    if (productQuantities == null || productQuantities.isEmpty()) {
        throw new IllegalArgumentException("Order must contain at least one product");
    }

    Customer customer = customerRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

    Order order = new Order();
    order.setCustomer(customer);
    order.setOrderDate(LocalDateTime.now());

    List<OrderItem> orderItems = new ArrayList<>();

    for (Map.Entry<Long, Integer> entry : productQuantities.entrySet()) {
        Long productId = entry.getKey();
        Integer quantity = entry.getValue();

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
            product.setStatus(ProductStatus.OUT_OF_STOCK); // match the enum/type in Product.java
        }
        productRepository.save(product);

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