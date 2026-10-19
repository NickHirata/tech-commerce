package com.br.techcommerce.orderservice.service;

import com.br.techcommerce.orderservice.dto.ProductRequest;
import com.br.techcommerce.orderservice.dto.ProductResponse;
import com.br.techcommerce.orderservice.application.exception.ConflictException;
import com.br.techcommerce.orderservice.application.exception.InvalidRequestException;
import com.br.techcommerce.orderservice.application.exception.ResourceNotFoundException;
import com.br.techcommerce.orderservice.entity.Inventory;
import com.br.techcommerce.orderservice.entity.Product;
import com.br.techcommerce.orderservice.port.out.InventoryRepository;
import com.br.techcommerce.orderservice.port.out.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;

    public ProductService(ProductRepository productRepository, InventoryRepository inventoryRepository) {
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        validate(request);
        if (productRepository.existsBySku(request.sku())) {
            throw new ConflictException("SKU already registered");
        }

        Product product = new Product();
        apply(product, request);
        product.setActive(request.active() == null || request.active());
        product.setCreatedAt(OffsetDateTime.now());
        product = productRepository.save(product);

        Inventory inventory = new Inventory();
        inventory.setProduct(product);
        inventory.setQuantity(request.initialStock() == null ? 0 : request.initialStock());
        inventory.setUpdatedAt(OffsetDateTime.now());
        inventoryRepository.save(inventory);

        return toResponse(product, inventory.getQuantity());
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return productRepository.findAll().stream()
                .map(product -> toResponse(product, stockOf(product.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(UUID id) {
        Product product = getProduct(id);
        return toResponse(product, stockOf(id));
    }

    @Transactional
    public ProductResponse update(UUID id, ProductRequest request) {
        validate(request);
        Product product = getProduct(id);
        if (!product.getSku().equals(request.sku()) && productRepository.existsBySku(request.sku())) {
            throw new ConflictException("SKU already registered");
        }
        apply(product, request);
        if (request.active() != null) {
            product.setActive(request.active());
        }
        return toResponse(productRepository.save(product), stockOf(id));
    }

    @Transactional
    public void deactivate(UUID id) {
        Product product = getProduct(id);
        product.setActive(false);
        productRepository.save(product);
    }

    private void validate(ProductRequest request) {
        if (request == null || isBlank(request.name()) || isBlank(request.sku()) || request.price() == null) {
            throw new InvalidRequestException("name, sku and price are required");
        }
        if (request.price().signum() < 0) {
            throw new InvalidRequestException("price must not be negative");
        }
        if (request.initialStock() != null && request.initialStock() < 0) {
            throw new InvalidRequestException("initialStock must not be negative");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private void apply(Product product, ProductRequest request) {
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setSku(request.sku());
    }

    private Product getProduct(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
    }

    private Integer stockOf(UUID productId) {
        return inventoryRepository.findByProductId(productId).map(Inventory::getQuantity).orElse(0);
    }

    private ProductResponse toResponse(Product product, Integer stock) {
        return new ProductResponse(product.getId(), product.getName(), product.getDescription(),
                product.getPrice(), product.getSku(), product.getActive(), stock, product.getCreatedAt());
    }
}
