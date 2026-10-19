package com.br.techcommerce.orderservice.controller;

import com.br.techcommerce.orderservice.dto.CartItemRequest;
import com.br.techcommerce.orderservice.dto.CartResponse;
import com.br.techcommerce.orderservice.port.in.CartOperations;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/carts")
public class CartController {
    private final CartOperations cartOperations;

    public CartController(CartOperations cartOperations) {
        this.cartOperations = cartOperations;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<CartResponse> findByUserId(@PathVariable UUID userId) {
        return ResponseEntity.ok(cartOperations.findByUserId(userId));
    }

    @PostMapping("/{userId}/items")
    public ResponseEntity<CartResponse> addItem(@PathVariable UUID userId, @RequestBody CartItemRequest request) {
        return ResponseEntity.ok(cartOperations.addItem(userId, request));
    }

    @PutMapping("/{userId}/items/{productId}")
    public ResponseEntity<CartResponse> setItemQuantity(@PathVariable UUID userId,
                                                        @PathVariable UUID productId,
                                                        @RequestBody CartItemRequest request) {
        return ResponseEntity.ok(cartOperations.setItemQuantity(userId, productId, request));
    }

    @DeleteMapping("/{userId}/items/{productId}")
    public ResponseEntity<Void> removeItem(@PathVariable UUID userId, @PathVariable UUID productId) {
        cartOperations.removeItem(userId, productId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> clear(@PathVariable UUID userId) {
        cartOperations.clear(userId);
        return ResponseEntity.noContent().build();
    }

}
