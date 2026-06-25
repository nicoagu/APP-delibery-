package com.deliveryapp.orderservice;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByClienteId(Long clienteId);
    List<Order> findByRestaurantId(Long restaurantId);
    List<Order> findByRepartidorId(Long repartidorId);
    List<Order> findByEstado(Order.Estado estado);
}
