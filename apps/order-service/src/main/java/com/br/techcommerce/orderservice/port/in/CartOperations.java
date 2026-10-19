package com.br.techcommerce.orderservice.port.in;

import com.br.techcommerce.orderservice.dto.CartItemRequest;
import com.br.techcommerce.orderservice.dto.CartResponse;

import java.util.List;
import java.util.UUID;

public interface CartOperations {
    CartResponse findByUserId(UUID userId);

    CartResponse addItem(UUID userId, CartItemRequest request);

    CartResponse setItemQuantity(UUID userId, UUID productId, CartItemRequest request);

    void removeItem(UUID userId, UUID productId);

    void clear(UUID userId);

    void removePurchasedItems(UUID userId, List<CartItemRequest> purchasedItems);
}
