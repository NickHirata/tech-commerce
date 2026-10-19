package com.br.techcommerce.orderservice.controller;

import com.br.techcommerce.orderservice.dto.InventoryRequest;
import com.br.techcommerce.orderservice.dto.InventoryResponse;
import com.br.techcommerce.orderservice.port.in.InventoryOperations;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventories")
public class InventoryController {

    private final InventoryOperations inventoryOperations;

    public InventoryController(InventoryOperations inventoryOperations) {
        this.inventoryOperations = inventoryOperations;
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<InventoryResponse> findByProductId(@PathVariable UUID productId) {
        return ResponseEntity.ok(inventoryOperations.findByProductId(productId));
    }

    @PatchMapping("/product/{productId}")
    public ResponseEntity<InventoryResponse> adjustStock(
            @PathVariable UUID productId,
            @RequestBody InventoryRequest request
    ) {
        return ResponseEntity.ok(inventoryOperations.adjustStock(productId, request));
    }
}
