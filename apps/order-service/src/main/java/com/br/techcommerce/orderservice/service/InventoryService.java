package com.br.techcommerce.orderservice.service;

import com.br.techcommerce.orderservice.dto.InventoryRequest;
import com.br.techcommerce.orderservice.dto.InventoryResponse;
import com.br.techcommerce.orderservice.entity.Inventory;
import com.br.techcommerce.orderservice.repository.InventoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @Transactional(readOnly = true)
    public InventoryResponse findByProductId(UUID productId) {
        return toResponse(getByProductId(productId));
    }

    /** Applies a delta to the stock: positive adds, negative removes. */
    @Transactional
    public InventoryResponse adjustStock(UUID productId, InventoryRequest request) {
        if (request == null || request.quantity() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "quantity is required");
        }
        Inventory inventory = getByProductId(productId);
        applyDelta(inventory, request.quantity());
        return toResponse(inventoryRepository.save(inventory));
    }

    /** Shared with OrderService to reserve/release stock. */
    @Transactional
    public void applyDelta(UUID productId, int delta) {
        Inventory inventory = getByProductId(productId);
        applyDelta(inventory, delta);
        inventoryRepository.save(inventory);
    }

    private void applyDelta(Inventory inventory, int delta) {
        int newQuantity = inventory.getQuantity() + delta;
        if (newQuantity < 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Insufficient stock");
        }
        inventory.setQuantity(newQuantity);
        inventory.setUpdatedAt(OffsetDateTime.now());
    }

    private Inventory getByProductId(UUID productId) {
        return inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inventory not found"));
    }

    private InventoryResponse toResponse(Inventory inventory) {
        return new InventoryResponse(inventory.getId(), inventory.getProduct().getId(),
                inventory.getQuantity(), inventory.getUpdatedAt());
    }
}
