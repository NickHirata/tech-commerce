package com.br.techcommerce.orderservice.repository;

import com.br.techcommerce.orderservice.entity.Product;
import com.br.techcommerce.orderservice.port.out.ProductRepository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaProductRepository extends JpaRepository<Product, UUID>,
        ProductRepository {
}
