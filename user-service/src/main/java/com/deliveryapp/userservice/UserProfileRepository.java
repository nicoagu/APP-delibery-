package com.deliveryapp.userservice;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
    Optional<UserProfile> findByAuthUserId(Long authUserId);
    List<UserProfile> findByRole(UserProfile.Role role);
    List<UserProfile> findByRoleAndDisponibleTrue(UserProfile.Role role);
    boolean existsByAuthUserId(Long authUserId);
}
