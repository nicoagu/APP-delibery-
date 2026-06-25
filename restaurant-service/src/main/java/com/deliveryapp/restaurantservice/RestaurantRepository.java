package com.deliveryapp.restaurantservice;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    List<Restaurant> findByActivoTrue();
    List<Restaurant> findByCategoriaAndActivoTrue(String categoria);
    Optional<Restaurant> findByOwnerAuthUserId(Long ownerAuthUserId);
    List<Restaurant> findByEstadoAndActivoTrue(Restaurant.Estado estado);
}
