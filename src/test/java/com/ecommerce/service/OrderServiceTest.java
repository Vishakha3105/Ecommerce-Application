package com.ecommerce.service;

import com.ecommerce.dto.CreateOrderRequest;
import com.ecommerce.dto.OrderDTO;
import com.ecommerce.entity.*;
import com.ecommerce.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private CartRepository cartRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private PaymentService paymentService;
    @Mock
    private EmailService emailService;

    @InjectMocks
    private OrderService orderService;

    private User testUser;
    private Cart testCart;
    private Product testProduct;
    private CartItem testCartItem;
    private CreateOrderRequest testRequest;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("test@example.com");
        testUser.setFirstName("Test");
        testUser.setLastName("User");

        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setName("Test Product");
        testProduct.setPrice(BigDecimal.valueOf(50.00));
        testProduct.setStockQuantity(10);
        testProduct.setIsActive(true);
        testProduct.setTrackInventory(true);

        testCart = new Cart(testUser);
        testCart.setId(1L);

        testCartItem = new CartItem(testCart, testProduct, 2);
        testCart.setItems(Arrays.asList(testCartItem));

        testRequest = new CreateOrderRequest();
        testRequest.setUserId(1L);
    }

    @Test
    void createOrder_WithValidData_ShouldCreateOrder() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(cartRepository.findByUser(testUser)).thenReturn(Optional.of(testCart));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(1L);
            return order;
        });

        // When
        OrderDTO result = orderService.createOrder(testRequest);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getUserId());
        verify(orderRepository, times(2)).save(any(Order.class));
        verify(emailService, times(1)).sendOrderConfirmationEmail(any(Order.class));
    }

    @Test
    void createOrder_WithEmptyCart_ShouldThrowException() {
        // Given
        testCart.setItems(Arrays.asList()); // Empty cart
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(cartRepository.findByUser(testUser)).thenReturn(Optional.of(testCart));

        // When & Then
        assertThrows(RuntimeException.class, () -> orderService.createOrder(testRequest));
    }

    @Test
    void updateOrderStatus_ShouldUpdateStatusAndSaveOrder() {
        // Given
        Order order = new Order();
        order.setId(1L);
        order.setStatus(OrderStatus.PENDING);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        // When
        OrderDTO result = orderService.updateOrderStatus(1L, OrderStatus.CONFIRMED, "Order confirmed");

        // Then
        assertEquals("CONFIRMED", result.getStatus());
        verify(orderRepository, times(1)).save(order);
    }
}

