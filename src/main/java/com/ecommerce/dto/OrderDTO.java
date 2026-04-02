package com.ecommerce.dto;

import com.ecommerce.entity.Order;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDTO {

    private Long id;
    private Long userId;
    private String username;

    @Builder.Default
    private List<OrderItemDTO> items = new ArrayList<>();

    private BigDecimal totalPrice;

    @NotBlank(message = "Shipping address is required")
    @Size(max = 255, message = "Address max 255 characters")
    private String shippingAddress;

    @Size(max = 100, message = "City max 100 characters")
    private String shippingCity;

    @Size(max = 10, message = "Postal code max 10 characters")
    private String shippingPostalCode;

    @Size(max = 100, message = "Country max 100 characters")
    private String shippingCountry;

    private Order.PaymentStatus paymentStatus;
    private Order.OrderStatus status;
    private String stripePaymentIntentId;
    private String stripeClientSecret;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
}
