package com.ecommerce.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartDTO {

    private Long id;
    private Long userId;

    @Builder.Default
    private List<CartItemDTO> items = new ArrayList<>();

    private BigDecimal totalPrice;
    private Integer totalItems;
}
