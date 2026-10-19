package com.br.techcommerce.orderservice.service;

import com.br.techcommerce.orderservice.application.exception.ConflictException;
import com.br.techcommerce.orderservice.application.exception.InvalidRequestException;
import com.br.techcommerce.orderservice.dto.CartItemRequest;
import com.br.techcommerce.orderservice.dto.CartItemResponse;
import com.br.techcommerce.orderservice.dto.CheckoutRequest;
import com.br.techcommerce.orderservice.dto.OrderItemRequest;
import com.br.techcommerce.orderservice.dto.OrderRequest;
import com.br.techcommerce.orderservice.dto.OrderResponse;
import com.br.techcommerce.orderservice.port.in.CartOperations;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class CheckoutService {
    private final CartOperations cartOperations;
    private final OrderService orderService;

    public CheckoutService(CartOperations cartOperations, OrderService orderService) {
        this.cartOperations = cartOperations;
        this.orderService = orderService;
    }

    public OrderResponse checkout(UUID userId, CheckoutRequest request) {
        List<CartItemResponse> cartItems = cartOperations.findByUserId(userId).items();
        Map<UUID, Integer> availableItems = new HashMap<>();
        cartItems.forEach(item -> availableItems.put(item.productId(), item.quantity()));
        if (availableItems.isEmpty()) {
            throw new ConflictException("Cart is empty");
        }

        List<OrderItemRequest> items = selectItems(request, availableItems);
        List<CartItemRequest> purchasedItems = items.stream()
                .map(item -> new CartItemRequest(item.productId(), item.quantity()))
                .toList();

        OrderResponse order = orderService.create(new OrderRequest(userId, items));
        cartOperations.removePurchasedItems(userId, purchasedItems);
        return order;
    }

    private List<OrderItemRequest> selectItems(CheckoutRequest request, Map<UUID, Integer> availableItems) {
        if (request == null || request.items() == null) {
            return availableItems.entrySet().stream()
                    .map(entry -> new OrderItemRequest(entry.getKey(), entry.getValue()))
                    .toList();
        }
        if (request.items().isEmpty()) {
            throw new InvalidRequestException("At least one cart item must be selected");
        }

        Set<UUID> selectedProductIds = new HashSet<>();
        List<OrderItemRequest> selectedItems = new ArrayList<>();
        for (OrderItemRequest item : request.items()) {
            if (item == null || item.productId() == null || item.quantity() == null || item.quantity() <= 0) {
                throw new InvalidRequestException("Each selected item needs productId and quantity > 0");
            }
            if (!selectedProductIds.add(item.productId())) {
                throw new InvalidRequestException("A product can only be selected once");
            }
            Integer availableQuantity = availableItems.get(item.productId());
            if (availableQuantity == null || item.quantity() > availableQuantity) {
                throw new ConflictException("Selected quantity exceeds the cart quantity for product: "
                        + item.productId());
            }
            selectedItems.add(item);
        }
        return selectedItems;
    }
}
