package com.ecommerce.service;

import com.ecommerce.dto.PaymentRequestDTO;
import com.ecommerce.dto.PaymentResponseDTO;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.Order.PaymentStatus;
import com.ecommerce.entity.User;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private OrderService orderService;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private PaymentService paymentService;

    private User user;
    private Order order;
    private PaymentRequestDTO paymentRequest;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .username("testuser")
                .build();

        order = Order.builder()
                .id(1L)
                .user(user)
                .totalPrice(new BigDecimal("99.99"))
                .paymentStatus(PaymentStatus.PENDING)
                .status(Order.OrderStatus.PENDING)
                .build();

        paymentRequest = PaymentRequestDTO.builder()
                .orderId(1L)
                .currency("usd")
                .build();
    }

    @Test
    void createPaymentIntent_OrderNotBelongsToUser() {
        User differentUser = User.builder()
                .id(2L)
                .username("differentuser")
                .build();

        Order differentOrder = Order.builder()
                .id(1L)
                .user(differentUser)
                .totalPrice(new BigDecimal("99.99"))
                .paymentStatus(PaymentStatus.PENDING)
                .build();

        when(orderRepository.findById(1L)).thenReturn(Optional.of(differentOrder));

        assertThrows(BadRequestException.class,
                () -> paymentService.createPaymentIntent(1L, paymentRequest));
    }

    @Test
    void createPaymentIntent_AlreadyPaid() {
        order.setPaymentStatus(PaymentStatus.PAID);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(BadRequestException.class,
                () -> paymentService.createPaymentIntent(1L, paymentRequest));
    }

    @Test
    void getPaymentStatus_Success() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        PaymentResponseDTO result = paymentService.getPaymentStatus(1L);

        assertNotNull(result);
        assertEquals("PENDING", result.getStatus().toUpperCase());
    }

    @Test
    void getPaymentStatus_OrderNotFound() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> paymentService.getPaymentStatus(1L));
    }
}
