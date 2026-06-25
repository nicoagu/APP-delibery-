package com.deliveryapp.reviewservice;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    Optional<Review> findByOrderId(Long orderId);
    List<Review> findByRestaurantId(Long restaurantId);
    List<Review> findByRepartidorId(Long repartidorId);
    boolean existsByOrderId(Long orderId);
}
