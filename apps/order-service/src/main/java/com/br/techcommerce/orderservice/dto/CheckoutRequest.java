package com.br.techcommerce.orderservice.dto;

import java.util.List;

/**
 * Items to purchase from the cart. When omitted, the entire cart is checked out.
 */
public record CheckoutRequest(List<OrderItemRequest> items) {
}
