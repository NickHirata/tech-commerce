package com.br.techcommerce.orderservice.service;

import com.br.techcommerce.orderservice.dto.OrderItemRequest;
import com.br.techcommerce.orderservice.dto.OrderItemResponse;
import com.br.techcommerce.orderservice.dto.OrderRequest;
import com.br.techcommerce.orderservice.dto.OrderResponse;
import com.br.techcommerce.orderservice.dto.OrderStatusRequest;
import com.br.techcommerce.orderservice.application.exception.ConflictException;
import com.br.techcommerce.orderservice.application.exception.InvalidRequestException;
import com.br.techcommerce.orderservice.application.exception.ResourceNotFoundException;
import com.br.techcommerce.orderservice.entity.Order;
import com.br.techcommerce.orderservice.entity.OrderItem;
import com.br.techcommerce.orderservice.entity.OrderStatus;
import com.br.techcommerce.orderservice.entity.Product;
import com.br.techcommerce.orderservice.port.in.InventoryOperations;
import com.br.techcommerce.orderservice.port.out.OrderRepository;
import com.br.techcommerce.orderservice.port.out.ProductRepository;
import com.br.techcommerce.orderservice.port.out.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final InventoryOperations inventoryService;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository,
                        UserRepository userRepository, InventoryOperations inventoryService) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.inventoryService = inventoryService;
    }

    @Transactional
    public OrderResponse create(OrderRequest request) {
        if (request == null || request.userId() == null || request.items() == null || request.items().isEmpty()) {
            throw new InvalidRequestException("userId and at least one item are required");
        }
        if (!userRepository.existsById(request.userId())) {
            throw new ResourceNotFoundException("User not found");
        }

        Order order = new Order();
        order.setUserId(request.userId());
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(OffsetDateTime.now());

        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemRequest itemRequest : request.items()) {
            if (itemRequest.productId() == null || itemRequest.quantity() == null || itemRequest.quantity() <= 0) {
                throw new InvalidRequestException("Each item needs productId and quantity > 0");
            }
            Product product = productRepository.findById(itemRequest.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
            if (!Boolean.TRUE.equals(product.getActive())) {
                throw new ConflictException("Product is inactive: " + product.getId());
            }
            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(itemRequest.quantity());
            item.setUnitPrice(product.getPrice());
            order.addItem(item);
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(itemRequest.quantity())));
        }
        order.setTotalAmount(total);
        Order savedOrder = orderRepository.save(order);
        orderCreatedEventPublisher.publish(new OrderCreatedEvent(savedOrder.getId()));
        return toResponse(savedOrder);
    }

    @Transactional
    @Override
    public void reserveStock(UUID orderId) {
        Order order = getOrder(orderId);
        if (order.getStatus() != OrderStatus.PENDING) {
            return;
        }
        for (OrderItem item : order.getItems()) {
            inventoryService.changeStock(item.getProduct().getId(), -item.getQuantity());
        }
        changeStatus(order, OrderStatus.CONFIRMED);
    }

    @Transactional
    @Override
    public void failStockReservation(UUID orderId) {
        Order order = getOrder(orderId);
        if (order.getStatus() == OrderStatus.PENDING) {
            changeStatus(order, OrderStatus.CANCELLED);
        }
    }
    }

    @Transactional(readOnly = true)
    public OrderResponse findById(UUID id) {
        return toResponse(getOrder(id));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> findByUserId(UUID userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public OrderResponse cancel(UUID id) {
        Order order = getOrder(id);
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new ConflictException("Order is already cancelled");
        }
        if (order.getStatus() == OrderStatus.SHIPPED) {
            throw new ConflictException("Shipped orders cannot be cancelled");
        }
        releaseStock(order);
        order.setStatus(OrderStatus.CANCELLED);
        return toResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse updateStatus(UUID id, OrderStatusRequest request) {
        if (request == null || request.status() == null) {
            throw new InvalidRequestException("status is required");
        }
        if (request.status() == OrderStatus.CANCELLED) {
            return cancel(id);
        }
        Order order = getOrder(id);
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new ConflictException("Cancelled orders cannot change status");
        }
        order.setStatus(request.status());
        return toResponse(orderRepository.save(order));
    }

    private void releaseStock(Order order) {
        for (OrderItem item : order.getItems()) {
            inventoryService.changeStock(item.getProduct().getId(), item.getQuantity());
        }
    }

    private Order getOrder(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
    }

    private OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(item -> new OrderItemResponse(item.getId(), item.getProduct().getId(),
                        item.getQuantity(), item.getUnitPrice()))
                .toList();
        return new OrderResponse(order.getId(), order.getUserId(), order.getStatus(),
                order.getTotalAmount(), items, order.getCreatedAt());
    }
}
