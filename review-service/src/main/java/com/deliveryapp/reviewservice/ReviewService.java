package com.deliveryapp.reviewservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.OptionalDouble;

@Service
public class ReviewService {

    private static final Logger log = LoggerFactory.getLogger(ReviewService.class);
    private final ReviewRepository repo;

    public ReviewService(ReviewRepository repo) { this.repo = repo; }

    public Review create(Review review) {
        log.info("Creando reseña — orderId: {} | calificación restaurante: {}",
                review.getOrderId(), review.getCalificacionRestaurante());

        if (repo.existsByOrderId(review.getOrderId())) {
            log.warn("Ya existe reseña para orderId: {}", review.getOrderId());
            throw new RuntimeException("Ya calificaste este pedido");
        }
        Review saved = repo.save(review);
        log.info("Reseña creada — id: {} | restauranteId: {}", saved.getId(), saved.getRestaurantId());
        return saved;
    }

    public Review getByOrderId(Long orderId) {
        return repo.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("No hay reseña para el pedido: " + orderId));
    }

    public List<Review> getByRestaurant(Long restaurantId) { return repo.findByRestaurantId(restaurantId); }
    public List<Review> getByRepartidor(Long repartidorId) { return repo.findByRepartidorId(repartidorId); }
    public List<Review> getAll() { return repo.findAll(); }

    public double getPromedioRestaurant(Long restaurantId) {
        List<Review> reviews = getByRestaurant(restaurantId);
        OptionalDouble avg = reviews.stream().mapToInt(Review::getCalificacionRestaurante).average();
        double promedio = avg.isPresent() ? Math.round(avg.getAsDouble() * 10) / 10.0 : 0.0;
        log.debug("Promedio calculado — restaurantId: {} | promedio: {} | total reseñas: {}",
                restaurantId, promedio, reviews.size());
        return promedio;
    }

    public double getPromedioRepartidor(Long repartidorId) {
        List<Review> reviews = getByRepartidor(repartidorId);
        OptionalDouble avg = reviews.stream()
                .filter(r -> r.getCalificacionRepartidor() != null)
                .mapToInt(Review::getCalificacionRepartidor).average();
        return avg.isPresent() ? Math.round(avg.getAsDouble() * 10) / 10.0 : 0.0;
    }
}
