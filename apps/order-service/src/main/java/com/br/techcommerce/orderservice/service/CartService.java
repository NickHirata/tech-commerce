package com.br.techcommerce.orderservice.service;

import com.br.techcommerce.orderservice.application.exception.ConflictException;
import com.br.techcommerce.orderservice.application.exception.InvalidRequestException;
import com.br.techcommerce.orderservice.application.exception.ResourceNotFoundException;
import com.br.techcommerce.orderservice.dto.CartItemRequest;
import com.br.techcommerce.orderservice.dto.CartItemResponse;
import com.br.techcommerce.orderservice.dto.CartResponse;
import com.br.techcommerce.orderservice.entity.Product;
import com.br.techcommerce.orderservice.port.in.CartOperations;
import com.br.techcommerce.orderservice.port.out.CartRepository;
import com.br.techcommerce.orderservice.port.out.ProductRepository;
import com.br.techcommerce.orderservice.port.out.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class CartService implements CartOperations {
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository, UserRepository userRepository,
                       ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    @Override
    public CartResponse findByUserId(UUID userId) {
        requireUser(userId);
        return toResponse(userId, cartRepository.findItems(userId));
    }

    @Override
    public CartResponse addItem(UUID userId, CartItemRequest request) {
        validateRequest(userId, request);
        requireActiveProduct(request.productId());

        int currentQuantity = cartRepository.findItems(userId).getOrDefault(request.productId(), 0);
        int newQuantity;
        try {
            newQuantity = Math.addExact(currentQuantity, request.quantity());
        } catch (ArithmeticException exception) {
            throw new InvalidRequestException("quantity is too large");
        }
        cartRepository.saveItem(userId, request.productId(), newQuantity);
        return findByUserId(userId);
    }

    @Override
    public CartResponse setItemQuantity(UUID userId, UUID productId, CartItemRequest request) {
        validateRequest(userId, request);
        if (!productId.equals(request.productId())) {
            throw new InvalidRequestException("productId in path must match productId in body");
        }
        requireActiveProduct(productId);
        cartRepository.saveItem(userId, productId, request.quantity());
        return findByUserId(userId);
    }

    @Override
    public void removeItem(UUID userId, UUID productId) {
        requireUser(userId);
        cartRepository.removeItem(userId, productId);
    }

    @Override
    public void clear(UUID userId) {
        requireUser(userId);
        cartRepository.clear(userId);
    }

    @Override
    public void removePurchasedItems(UUID userId, List<CartItemRequest> purchasedItems) {
        requireUser(userId);
        Map<UUID, Integer> currentItems = cartRepository.findItems(userId);
        for (CartItemRequest purchasedItem : purchasedItems) {
            Integer currentQuantity = currentItems.get(purchasedItem.productId());
            if (currentQuantity == null || purchasedItem.quantity() > currentQuantity) {
                throw new ConflictException("Cart changed while the order was being completed");
            }
            int remainingQuantity = currentQuantity - purchasedItem.quantity();
            if (remainingQuantity == 0) {
                cartRepository.removeItem(userId, purchasedItem.productId());
            } else {
                cartRepository.saveItem(userId, purchasedItem.productId(), remainingQuantity);
            }
        }
    }

    private void validateRequest(UUID userId, CartItemRequest request) {
        requireUser(userId);
        if (request == null || request.productId() == null || request.quantity() == null || request.quantity() <= 0) {
            throw new InvalidRequestException("productId and quantity > 0 are required");
        }
    }

    private void requireUser(UUID userId) {
        if (userId == null || !userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found");
        }
    }

    private void requireActiveProduct(UUID productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new ConflictException("Product is inactive: " + productId);
        }
    }

    private CartResponse toResponse(UUID userId, Map<UUID, Integer> items) {
        List<CartItemResponse> responseItems = items.entrySet().stream()
                .map(entry -> new CartItemResponse(entry.getKey(), entry.getValue()))
                .toList();
        return new CartResponse(userId, responseItems);
    }
}
