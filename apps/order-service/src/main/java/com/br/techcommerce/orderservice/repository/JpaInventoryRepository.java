package com.br.techcommerce.orderservice.repository;

import com.br.techcommerce.orderservice.entity.Inventory;
import com.br.techcommerce.orderservice.port.out.InventoryRepository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaInventoryRepository extends JpaRepository<Inventory, UUID>,
        InventoryRepository {
}
