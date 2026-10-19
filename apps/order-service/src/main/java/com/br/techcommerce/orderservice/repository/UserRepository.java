package com.br.techcommerce.orderservice.repository;

import com.br.techcommerce.orderservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
}
