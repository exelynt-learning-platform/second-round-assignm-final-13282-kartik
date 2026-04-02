package com.ecommerce.service;

import com.ecommerce.dto.PaymentRequestDTO;
import com.ecommerce.dto.PaymentResponseDTO;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.Order.PaymentStatus;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.PaymentProcessingException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.OrderRepository;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.model.StripeObject;
import com.stripe.net.Webhook;
import com.stripe.param.PaymentIntentCreateParams;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final OrderService orderService;
    private final OrderRepository orderRepository;

    @Value("${stripe.api.key}")
    private String stripeApiKey;

    @Value("${stripe.webhook.secret}")
    private String webhookSecret;

    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeApiKey;
    }

    @Transactional
    public PaymentResponseDTO createPaymentIntent(Long userId, PaymentRequestDTO requestDTO) {
        Order order = orderRepository.findById(requestDTO.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", requestDTO.getOrderId()));

        // Verify the order belongs to the user
        if (!order.getUser().getId().equals(userId)) {
            throw new BadRequestException("Order does not belong to current user");
        }

        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            throw new BadRequestException("Order is already paid");
        }

        if (order.getPaymentStatus() == PaymentStatus.REFUNDED) {
            throw new BadRequestException("Order has been refunded");
        }

        try {
            String currency = requestDTO.getCurrency() != null ?
                    requestDTO.getCurrency().toLowerCase() : "usd";

            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                    .setAmount(order.getTotalPrice().multiply(new java.math.BigDecimal(100)).longValue()) // Convert to cents
                    .setCurrency(currency)
                    .setAutomaticPaymentMethods(
                            PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                    .setEnabled(true)
                                    .build()
                    )
                    .putMetadata("order_id", order.getId().toString())
                    .putMetadata("user_id", userId.toString())
                    .build();

            PaymentIntent paymentIntent = PaymentIntent.create(params);

            // Update order with payment intent ID
            orderService.updateOrderStripeDetails(order.getId(), paymentIntent.getId(), paymentIntent.getClientSecret());

            return PaymentResponseDTO.builder()
                    .clientSecret(paymentIntent.getClientSecret())
                    .paymentIntentId(paymentIntent.getId())
                    .status(paymentIntent.getStatus())
                    .message("Payment intent created successfully")
                    .build();

        } catch (StripeException e) {
            log.error("Stripe error: {}", e.getMessage());
            throw new PaymentProcessingException("Failed to create payment intent: " + e.getMessage());
        }
    }

    @Transactional
    public void handleWebhookEvent(String payload, String sigHeader) {
        try {
            Event event = Webhook.constructEvent(payload, sigHeader, webhookSecret);

            log.info("Processing webhook event: {}", event.getType());

            switch (event.getType()) {
                case "payment_intent.succeeded":
                    handlePaymentIntentSucceeded(event);
                    break;
                case "payment_intent.payment_failed":
                    handlePaymentIntentFailed(event);
                    break;
                default:
                    log.info("Unhandled event type: {}", event.getType());
            }

        } catch (Exception e) {
            log.error("Error processing webhook: {}", e.getMessage());
            throw new PaymentProcessingException("Webhook processing failed: " + e.getMessage());
        }
    }

    private void handlePaymentIntentSucceeded(Event event) {
        StripeObject stripeObject = event.getDataObjectDeserializer().getObject().orElse(null);
        if (stripeObject instanceof PaymentIntent) {
            PaymentIntent paymentIntent = (PaymentIntent) stripeObject;
            log.info("Payment succeeded: {}", paymentIntent.getId());

            orderService.updateOrderPaymentStatus(paymentIntent.getId(), PaymentStatus.PAID);
        }
    }

    private void handlePaymentIntentFailed(Event event) {
        StripeObject stripeObject = event.getDataObjectDeserializer().getObject().orElse(null);
        if (stripeObject instanceof PaymentIntent) {
            PaymentIntent paymentIntent = (PaymentIntent) stripeObject;
            log.warn("Payment failed: {}", paymentIntent.getId());

            orderService.updateOrderPaymentStatus(paymentIntent.getId(), PaymentStatus.FAILED);
        }
    }

    public PaymentResponseDTO getPaymentStatus(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        String status = order.getPaymentStatus().name().toLowerCase();

        return PaymentResponseDTO.builder()
                .paymentIntentId(order.getStripePaymentIntentId())
                .status(status)
                .message("Payment status retrieved")
                .build();
    }
}
