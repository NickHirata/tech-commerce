package com.br.techcommerce.orderservice.dto;

import com.br.techcommerce.orderservice.entity.OrderStatus;

import java.io.Serializable;

public record OrderStatusRequest(OrderStatus status) implements Serializable {
}
