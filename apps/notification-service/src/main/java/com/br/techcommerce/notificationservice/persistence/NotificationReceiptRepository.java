package com.br.techcommerce.notificationservice.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface NotificationReceiptRepository extends JpaRepository<NotificationReceipt, UUID> {
}
