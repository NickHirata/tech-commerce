package com.br.techcommerce.orderservice.repository;

import com.br.techcommerce.orderservice.entity.Order;
import com.br.techcommerce.orderservice.port.out.OrderRepository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaOrderRepository extends JpaRepository<Order, UUID>,
        OrderRepository {
}
