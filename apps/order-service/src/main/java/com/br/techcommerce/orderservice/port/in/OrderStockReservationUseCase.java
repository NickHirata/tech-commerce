package com.br.techcommerce.orderservice.port.in;

import java.util.UUID;

/** Use cases invoked when an order needs its stock reserved or reservation failed. */
public interface OrderStockReservationUseCase {
    void reserveStock(UUID orderId);

    void failStockReservation(UUID orderId);
}
