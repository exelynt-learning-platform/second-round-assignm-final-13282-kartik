package com.ecommerce.service;

import com.ecommerce.dto.OrderDTO;
import com.ecommerce.entity.*;
import com.ecommerce.entity.Order.OrderStatus;
import com.ecommerce.entity.Order.PaymentStatus;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private OrderService orderService;

    private User user;
    private Product product;
    private Cart cart;
    private CartItem cartItem;
    private Order order;
    private OrderDTO orderDTO;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .username("testuser")
                .build();

        product = Product.builder()
                .id(1L)
                .name("Test Product")
                .price(new BigDecimal("99.99"))
                .stockQuantity(10)
                .active(true)
                .build();

        cartItem = CartItem.builder()
                .id(1L)
                .product(product)
                .quantity(2)
                .build();

        cart = Cart.builder()
                .id(1L)
                .user(user)
                .items(new java.util.ArrayList<>(Collections.singletonList(cartItem)))
                .build();

        order = Order.builder()
                .id(1L)
                .user(user)
                .totalPrice(new BigDecimal("199.98"))
                .paymentStatus(PaymentStatus.PENDING)
                .status(OrderStatus.PENDING)
                .shippingAddress("123 Test Street")
                .items(new java.util.ArrayList<>())
                .build();

        orderDTO = OrderDTO.builder()
                .shippingAddress("123 Test Street")
                .shippingCity("Test City")
                .shippingPostalCode("12345")
                .shippingCountry("USA")
                .build();
    }

    @Test
    void createOrder_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);

        OrderDTO result = orderService.createOrder(1L, orderDTO);

        assertNotNull(result);
        assertEquals(OrderStatus.PENDING, result.getStatus());
        assertEquals(PaymentStatus.PENDING, result.getPaymentStatus());
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void createOrder_EmptyCart() {
        cart.getItems().clear();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));

        assertThrows(BadRequestException.class, () -> orderService.createOrder(1L, orderDTO));
    }

    @Test
    void getOrderById_Success() {
        Order orderWithItems = Order.builder()
                .id(1L)
                .user(user)
                .totalPrice(new BigDecimal("199.98"))
                .paymentStatus(PaymentStatus.PAID)
                .status(OrderStatus.CONFIRMED)
                .shippingAddress("123 Test Street")
                .items(new java.util.ArrayList<>())
                .build();

        when(orderRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(orderWithItems));

        OrderDTO result = orderService.getOrderById(1L, 1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void cancelOrder_Success() {
        Order cancellableOrder = Order.builder()
                .id(1L)
                .user(user)
                .totalPrice(new BigDecimal("199.98"))
                .paymentStatus(PaymentStatus.PENDING)
                .status(OrderStatus.PENDING)
                .shippingAddress("123 Test Street")
                .items(new java.util.ArrayList<>(Arrays.asList(
                        OrderItem.builder().product(product).quantity(2).build()
                )))
                .build();

        when(orderRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(cancellableOrder));
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(orderRepository.save(any(Order.class))).thenReturn(cancellableOrder);

        orderService.cancelOrder(1L, 1L);

        assertEquals(OrderStatus.CANCELLED, cancellableOrder.getStatus());
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void getUserOrders_Success() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Order> orderPage = new PageImpl<>(Arrays.asList(order), pageable, 1);
        when(orderRepository.findByUserIdOrderByCreatedAtDesc(1L, pageable)).thenReturn(orderPage);

        Page<OrderDTO> result = orderService.getUserOrders(1L, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }
}
