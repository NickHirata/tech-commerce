package com.br.techcommerce.orderservice.port.out;

import java.util.Map;
import java.util.UUID;

public interface CartRepository {
    Map<UUID, Integer> findItems(UUID userId);

    void saveItem(UUID userId, UUID productId, int quantity);

    void removeItem(UUID userId, UUID productId);

    void clear(UUID userId);
}
