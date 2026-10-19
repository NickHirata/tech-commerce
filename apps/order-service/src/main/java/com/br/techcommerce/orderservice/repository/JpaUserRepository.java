package com.br.techcommerce.orderservice.repository;

import com.br.techcommerce.orderservice.entity.User;
import com.br.techcommerce.orderservice.port.out.UserRepository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaUserRepository extends JpaRepository<User, UUID>,
        UserRepository {
}
