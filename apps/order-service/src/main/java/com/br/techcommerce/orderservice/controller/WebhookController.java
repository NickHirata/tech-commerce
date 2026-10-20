package com.br.techcommerce.orderservice.controller;

import com.br.techcommerce.orderservice.application.exception.InvalidRequestException;
import com.br.techcommerce.orderservice.dto.OrderResponse;
import com.br.techcommerce.orderservice.dto.OrderWebhookRequest;
import com.br.techcommerce.orderservice.service.OrderService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@RestController
@RequestMapping("/api/v1/webhooks/orders")
public class WebhookController {
    private static final String SECRET_HEADER = "X-Webhook-Secret";

    private final OrderService orderService;
    private final String webhookSecret;

    public WebhookController(OrderService orderService,
                             @Value("${webhooks.secret:}") String webhookSecret) {
        this.orderService = orderService;
        this.webhookSecret = webhookSecret;
    }

    @PostMapping("/payment-approved")
    public OrderResponse paymentApproved(@RequestHeader(name = SECRET_HEADER, required = false) String secret,
                                        @RequestBody OrderWebhookRequest request) {
        authenticate(secret);
        if (request == null || request.orderId() == null) throw new InvalidRequestException("orderId is required");
        return orderService.markPaymentApproved(request.orderId());
    }

    @PostMapping("/product-dispatched")
    public OrderResponse productDispatched(@RequestHeader(name = SECRET_HEADER, required = false) String secret,
                                           @RequestBody OrderWebhookRequest request) {
        authenticate(secret);
        if (request == null || request.orderId() == null) throw new InvalidRequestException("orderId is required");
        return orderService.markProductDispatched(request.orderId());
    }

    private void authenticate(String receivedSecret) {
        if (webhookSecret.isBlank() || receivedSecret == null
                || !MessageDigest.isEqual(webhookSecret.getBytes(StandardCharsets.UTF_8),
                receivedSecret.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid webhook secret");
        }
    }
}
