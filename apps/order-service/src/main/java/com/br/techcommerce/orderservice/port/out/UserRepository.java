package com.br.techcommerce.orderservice.port.out;

import java.util.UUID;

public interface UserRepository {
    boolean existsById(UUID id);
}
