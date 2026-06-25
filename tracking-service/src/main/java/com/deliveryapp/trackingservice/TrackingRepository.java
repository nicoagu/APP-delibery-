package com.deliveryapp.trackingservice;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TrackingRepository extends JpaRepository<TrackingSession, Long> {
    Optional<TrackingSession> findByOrderId(Long orderId);
}
