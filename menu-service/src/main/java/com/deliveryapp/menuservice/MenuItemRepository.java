package com.deliveryapp.menuservice;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    List<MenuItem> findByRestaurantIdAndActivoTrue(Long restaurantId);
    List<MenuItem> findByRestaurantIdAndDisponibleTrueAndActivoTrue(Long restaurantId);
    List<MenuItem> findByRestaurantIdAndCategoriaAndActivoTrue(Long restaurantId, String categoria);
}
