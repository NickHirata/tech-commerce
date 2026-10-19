package com.br.techcommerce.orderservice.port.in;

import com.br.techcommerce.orderservice.dto.InventoryRequest;
import com.br.techcommerce.orderservice.dto.InventoryResponse;

import java.util.UUID;

public interface InventoryOperations {
    InventoryResponse findByProductId(UUID productId);

    InventoryResponse adjustStock(UUID productId, InventoryRequest request);

    void changeStock(UUID productId, int quantityChange);
}
