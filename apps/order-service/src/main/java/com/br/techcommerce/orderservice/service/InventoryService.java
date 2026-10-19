package com.br.techcommerce.orderservice.service;

import com.br.techcommerce.orderservice.dto.InventoryRequest;
import com.br.techcommerce.orderservice.dto.InventoryResponse;
import com.br.techcommerce.orderservice.application.exception.ConflictException;
import com.br.techcommerce.orderservice.application.exception.InvalidRequestException;
import com.br.techcommerce.orderservice.application.exception.ResourceNotFoundException;
import com.br.techcommerce.orderservice.entity.Inventory;
import com.br.techcommerce.orderservice.port.in.InventoryOperations;
import com.br.techcommerce.orderservice.port.out.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class InventoryService implements InventoryOperations {

    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @Transactional(readOnly = true)
    @Override
    public InventoryResponse findByProductId(UUID productId) {
        return toResponse(getByProductId(productId));
    }

    /** Applies a delta to the stock: positive adds, negative removes. */
    @Transactional
    @Override
    public InventoryResponse adjustStock(UUID productId, InventoryRequest request) {
        if (request == null || request.quantity() == null) {
            throw new InvalidRequestException("quantity is required");
        }
        Inventory inventory = getByProductId(productId);
        changeStock(inventory, request.quantity());
        return toResponse(inventoryRepository.save(inventory));
    }

    /** Shared with OrderService to reserve/release stock. */
    @Transactional
    @Override
    public void changeStock(UUID productId, int quantityChange) {
        Inventory inventory = getByProductId(productId);
        changeStock(inventory, quantityChange);
        inventoryRepository.save(inventory);
    }

    private void changeStock(Inventory inventory, int quantityChange) {
        int newQuantity = inventory.getQuantity() + quantityChange;
        if (newQuantity < 0) {
            throw new ConflictException("Insufficient stock");
        }
        inventory.setQuantity(newQuantity);
        inventory.setUpdatedAt(OffsetDateTime.now());
    }

    private Inventory getByProductId(UUID productId) {
        return inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found"));
    }

    private InventoryResponse toResponse(Inventory inventory) {
        return new InventoryResponse(inventory.getId(), inventory.getProduct().getId(),
                inventory.getQuantity(), inventory.getUpdatedAt());
    }
}
