package com.br.techcommerce.orderservice.port.out;

import com.br.techcommerce.orderservice.entity.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository {
    boolean existsById(UUID id);

    Optional<User> findById(UUID id);
}
