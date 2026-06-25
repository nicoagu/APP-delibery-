package com.deliveryapp.reviewservice;

import com.deliveryapp.reviewservice.config.RoleValidator;
import com.deliveryapp.reviewservice.dto.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService service;

    public ReviewController(ReviewService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<ReviewResponseDTO> create(@RequestBody @Valid ReviewRequestDTO dto,
                                                     HttpServletRequest request) {
        RoleValidator.require(request, "CLIENTE", "ADMIN");
        Review r = new Review();
        r.setOrderId(dto.orderId()); r.setClienteId(dto.clienteId()); r.setRestaurantId(dto.restaurantId());
        r.setRepartidorId(dto.repartidorId()); r.setCalificacionRestaurante(dto.calificacionRestaurante());
        r.setCalificacionRepartidor(dto.calificacionRepartidor()); r.setComentario(dto.comentario());
        return ResponseEntity.status(HttpStatus.CREATED).body(ReviewResponseDTO.from(service.create(r)));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ReviewResponseDTO> getByOrderId(@PathVariable Long orderId) {
        return ResponseEntity.ok(ReviewResponseDTO.from(service.getByOrderId(orderId)));
    }

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<ReviewResponseDTO>> getByRestaurant(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(service.getByRestaurant(restaurantId).stream().map(ReviewResponseDTO::from).toList());
    }

    @GetMapping("/restaurant/{restaurantId}/promedio")
    public ResponseEntity<Double> getPromedioRestaurant(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(service.getPromedioRestaurant(restaurantId));
    }

    @GetMapping("/repartidor/{repartidorId}")
    public ResponseEntity<List<ReviewResponseDTO>> getByRepartidor(@PathVariable Long repartidorId,
                                                                     HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "REPARTIDOR");
        return ResponseEntity.ok(service.getByRepartidor(repartidorId).stream().map(ReviewResponseDTO::from).toList());
    }

    @GetMapping("/repartidor/{repartidorId}/promedio")
    public ResponseEntity<Double> getPromedioRepartidor(@PathVariable Long repartidorId) {
        return ResponseEntity.ok(service.getPromedioRepartidor(repartidorId));
    }

    @GetMapping
    public ResponseEntity<List<ReviewResponseDTO>> getAll(HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        return ResponseEntity.ok(service.getAll().stream().map(ReviewResponseDTO::from).toList());
    }
}
