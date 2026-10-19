package com.br.techcommerce.orderservice.port.out;

import com.br.techcommerce.orderservice.entity.Product;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository {
    boolean existsBySku(String sku);

    Optional<Product> findById(UUID id);

    List<Product> findAll();

    Product save(Product product);
}
