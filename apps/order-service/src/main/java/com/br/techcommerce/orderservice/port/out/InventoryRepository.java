package com.br.techcommerce.orderservice.port.out;

import com.br.techcommerce.orderservice.entity.Inventory;

import java.util.Optional;
import java.util.UUID;

public interface InventoryRepository {
    Optional<Inventory> findByProductId(UUID productId);

    Inventory save(Inventory inventory);
}
