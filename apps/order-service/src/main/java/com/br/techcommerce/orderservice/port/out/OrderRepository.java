package com.br.techcommerce.orderservice.port.out;

import com.br.techcommerce.orderservice.entity.Order;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {
    Optional<Order> findById(UUID id);

    List<Order> findByUserIdOrderByCreatedAtDesc(UUID userId);

    Order save(Order order);
}
