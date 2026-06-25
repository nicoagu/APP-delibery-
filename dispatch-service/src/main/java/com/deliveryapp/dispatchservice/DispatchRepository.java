package com.deliveryapp.dispatchservice;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DispatchRepository extends JpaRepository<Dispatch, Long> {
    Optional<Dispatch> findByOrderId(Long orderId);
    List<Dispatch> findByEstado(Dispatch.Estado estado);
}
