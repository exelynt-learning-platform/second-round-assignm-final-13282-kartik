package com.ecommerce.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentResponseDTO {

    private String clientSecret;
    private String paymentIntentId;
    private String status;
    private String message;
}
