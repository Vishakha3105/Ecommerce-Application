package com.ecommerce.service;

import com.ecommerce.dto.*;
import com.ecommerce.entity.*;
import com.ecommerce.repository.*;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.repository.CartRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private EmailService emailService;

    public OrderDTO createOrder(CreateOrderRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        // Validate stock availability for all items
        validateCartStock(cart);

        // Create order
        Order order = new Order();
        order.setUser(user);
        order.setOrderNumber(generateOrderNumber());
        order.setStatus(OrderStatus.PENDING);

        // Calculate amounts
        BigDecimal subtotal = cart.getTotalAmount();
        BigDecimal taxAmount = calculateTax(subtotal);
        BigDecimal shippingAmount = calculateShipping(request.getShippingMethod());
        BigDecimal discountAmount = calculateDiscount(subtotal, request.getDiscountCode());

        order.setSubtotal(subtotal);
        order.setTaxAmount(taxAmount);
        order.setShippingAmount(shippingAmount);
        order.setDiscountAmount(discountAmount);
        order.calculateTotalAmount();

        // Set addresses from request
        setOrderAddresses(order, request);

        // Set additional details
        order.setOrderNotes(request.getOrderNotes());

        Order savedOrder = orderRepository.save(order);

        // Create order items and update inventory
        createOrderItemsAndUpdateInventory(savedOrder, cart);

        // Process payment if payment method provided
        if (request.getPaymentMethod() != null) {
            processOrderPayment(savedOrder, request.getPaymentMethod(), request.getPaymentDetails());
        }

        // Clear cart after successful order creation
        cart.clearItems();
        cartRepository.save(cart);

        // Send order confirmation email (async)
        emailService.sendOrderConfirmationEmail(savedOrder);

        return convertToDTO(orderRepository.save(savedOrder));
    }

    public List<OrderDTO> getUserOrders(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return orderRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Page<OrderDTO> getAllOrders(Pageable pageable) {
        return orderRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    public Page<OrderDTO> getOrdersByStatus(OrderStatus status, Pageable pageable) {
        return orderRepository.findByStatusOrderByCreatedAtDesc(status, pageable)
                .map(this::convertToDTO);
    }

    public Optional<OrderDTO> getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .map(this::convertToDTO);
    }

    public Optional<OrderDTO> getUserOrderById(Long orderId, Long userId) {
        return orderRepository.findByIdAndUserId(orderId, userId)
                .map(this::convertToDTO);
    }

    public OrderDTO updateOrderStatus(Long orderId, OrderStatus newStatus, String notes) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        OrderStatus oldStatus = order.getStatus();
        order.setStatus(newStatus);

        // Update timestamps based on status
        switch (newStatus) {
            case CONFIRMED:
                // Reserve inventory when order is confirmed
                reserveOrderInventory(order);
                break;
            case SHIPPED:
                order.setShippedAt(LocalDateTime.now());
                order.setTrackingNumber(generateTrackingNumber());
                emailService.sendShippingNotificationEmail(order);
                break;
            case DELIVERED:
                order.setDeliveredAt(LocalDateTime.now());
                emailService.sendDeliveryNotificationEmail(order);
                break;
            case CANCELLED:
                // Restore inventory when order is cancelled
                restoreOrderInventory(order);
                if (hasSuccessfulPayments(order)) {
                    // Initiate refund process
                    paymentService.initiateRefund(order);
                }
                emailService.sendCancellationNotificationEmail(order);
                break;
        }

        // Add status change note
        if (notes != null && !notes.trim().isEmpty()) {
            order.setOrderNotes(order.getOrderNotes() + "\n[" + LocalDateTime.now() + "] Status changed from " +
                    oldStatus + " to " + newStatus + ": " + notes);
        }

        Order savedOrder = orderRepository.save(order);
        return convertToDTO(savedOrder);
    }

    public OrderDTO addTrackingNumber(Long orderId, String trackingNumber) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setTrackingNumber(trackingNumber);
        if (order.getStatus() == OrderStatus.CONFIRMED) {
            order.setStatus(OrderStatus.SHIPPED);
            order.setShippedAt(LocalDateTime.now());
        }

        Order savedOrder = orderRepository.save(order);
        emailService.sendShippingNotificationEmail(savedOrder);

        return convertToDTO(savedOrder);
    }

    public List<OrderDTO> getLowInventoryOrders() {
        // Orders that might be affected by low inventory
        return orderRepository.findOrdersWithLowInventoryItems().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Private helper methods
    private void validateCartStock(Cart cart) {
        for (CartItem item : cart.getItems()) {
            Product product = item.getProduct();
            if (product.getTrackInventory() && product.getStockQuantity() < item.getQuantity()) {
                throw new RuntimeException("Insufficient stock for: " + product.getName() +
                        ". Available: " + product.getStockQuantity() + ", Required: " + item.getQuantity());
            }
        }
    }

    private void createOrderItemsAndUpdateInventory(Order order, Cart cart) {
        for (CartItem cartItem : cart.getItems()) {
            // Create order item
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(cartItem.getPrice());
            orderItem.setProductName(cartItem.getProduct().getName());
            orderItem.setProductSku(cartItem.getProduct().getSku());

            order.getOrderItems().add(orderItem);

            // Update inventory (reduce stock)
            Product product = cartItem.getProduct();
            if (product.getTrackInventory()) {
                int newStock = product.getStockQuantity() - cartItem.getQuantity();
                product.setStockQuantity(Math.max(0, newStock));
                productRepository.save(product);
            }
        }
    }

    private void processOrderPayment(Order order, String paymentMethod, PaymentDetailsDTO paymentDetails) {
        try {
            PaymentResult result = paymentService.processPayment(
                    order.getTotalAmount(),
                    paymentMethod,
                    paymentDetails,
                    order.getOrderNumber()
            );

            if (result.isSuccess()) {
                order.setStatus(OrderStatus.CONFIRMED);
                // Payment record will be created by PaymentService
            } else {
                order.setStatus(OrderStatus.PENDING);
                order.setOrderNotes(order.getOrderNotes() + "\nPayment failed: " + result.getMessage());
            }
        } catch (Exception e) {
            order.setOrderNotes(order.getOrderNotes() + "\nPayment processing error: " + e.getMessage());
        }
    }

    private void reserveOrderInventory(Order order) {
        // Additional inventory reservation logic if needed
        // This is called when order status changes to CONFIRMED
    }

    private void restoreOrderInventory(Order order) {
        for (OrderItem item : order.getOrderItems()) {
            Product product = item.getProduct();
            if (product.getTrackInventory()) {
                product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
                productRepository.save(product);
            }
        }
    }

    private boolean hasSuccessfulPayments(Order order) {
        return order.getPayments().stream()
                .anyMatch(payment -> payment.getStatus() == PaymentStatus.COMPLETED);
    }

    private String generateOrderNumber() {
        return "ORD-" + System.currentTimeMillis() + "-" +
                UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private String generateTrackingNumber() {
        return "TRK-" + System.currentTimeMillis() + "-" +
                UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    private BigDecimal calculateTax(BigDecimal subtotal) {
        // Simple tax calculation - 8% tax
        return subtotal.multiply(BigDecimal.valueOf(0.08));
    }

    private BigDecimal calculateShipping(String shippingMethod) {
        // Shipping calculation based on method
        if (shippingMethod == null) return BigDecimal.valueOf(10.00); // Standard

        switch (shippingMethod.toUpperCase()) {
            case "EXPRESS": return BigDecimal.valueOf(25.00);
            case "OVERNIGHT": return BigDecimal.valueOf(50.00);
            case "FREE": return BigDecimal.ZERO;
            default: return BigDecimal.valueOf(10.00);
        }
    }

    private BigDecimal calculateDiscount(BigDecimal subtotal, String discountCode) {
        if (discountCode == null || discountCode.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }

        // Simple discount logic - extend as needed
        switch (discountCode.toUpperCase()) {
            case "SAVE10": return subtotal.multiply(BigDecimal.valueOf(0.10));
            case "SAVE20": return subtotal.multiply(BigDecimal.valueOf(0.20));
            case "WELCOME": return BigDecimal.valueOf(5.00);
            default: return BigDecimal.ZERO;
        }
    }

    private void setOrderAddresses(Order order, CreateOrderRequest request) {
        // Set shipping address
        ShippingAddressDTO shipping = request.getShippingAddress();
        order.setShippingStreetAddress(shipping.getStreetAddress());
        order.setShippingCity(shipping.getCity());
        order.setShippingState(shipping.getState());
        order.setShippingPostalCode(shipping.getPostalCode());
        order.setShippingCountry(shipping.getCountry());

        // Set billing address (use shipping if not provided)
        ShippingAddressDTO billing = request.getBillingAddress() != null ?
                request.getBillingAddress() : shipping;
        order.setBillingStreetAddress(billing.getStreetAddress());
        order.setBillingCity(billing.getCity());
        order.setBillingState(billing.getState());
        order.setBillingPostalCode(billing.getPostalCode());
        order.setBillingCountry(billing.getCountry());
    }

    private OrderDTO convertToDTO(Order order) {
        return new OrderDTO(
                order.getId(),
                order.getOrderNumber(),
                order.getUser().getId(),
                order.getUser().getFullName(),
                order.getStatus().name(),
                order.getSubtotal(),
                order.getTaxAmount(),
                order.getShippingAmount(),
                order.getDiscountAmount(),
                order.getTotalAmount(),
                order.getTrackingNumber(),
                order.getCreatedAt(),
                order.getShippedAt(),
                order.getDeliveredAt(),
                order.getOrderItems().size(),
                order.getOrderNotes()
        );
    }
}
