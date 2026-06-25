package com.deliveryapp.trackingservice;

import com.deliveryapp.trackingservice.config.RoleValidator;
import com.deliveryapp.trackingservice.dto.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tracking")
public class TrackingController {

    private final TrackingService service;

    public TrackingController(TrackingService service) { this.service = service; }

    // Endpoint interno — llamado por dispatch-service
    @PostMapping("/iniciar")
    public ResponseEntity<TrackingResponseDTO> iniciar(@RequestBody @Valid TrackingInitDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(TrackingResponseDTO.from(service.iniciar(dto.orderId(), dto.repartidorId())));
    }

    @PatchMapping("/order/{orderId}/ubicacion")
    public ResponseEntity<TrackingResponseDTO> actualizarUbicacion(@PathVariable Long orderId,
                                                                     @RequestBody @Valid LocationUpdateDTO dto,
                                                                     HttpServletRequest request) {
        RoleValidator.require(request, "REPARTIDOR", "ADMIN");
        return ResponseEntity.ok(TrackingResponseDTO.from(
                service.actualizarUbicacion(orderId, dto.latitud(), dto.longitud())));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<TrackingResponseDTO> getByOrderId(@PathVariable Long orderId,
                                                              HttpServletRequest request) {
        RoleValidator.require(request, "CLIENTE", "REPARTIDOR", "ADMIN", "RESTAURANTE");
        return ResponseEntity.ok(TrackingResponseDTO.from(service.getByOrderId(orderId)));
    }

    @PatchMapping("/order/{orderId}/finalizar")
    public ResponseEntity<TrackingResponseDTO> finalizar(@PathVariable Long orderId,
                                                           HttpServletRequest request) {
        RoleValidator.require(request, "REPARTIDOR", "ADMIN");
        return ResponseEntity.ok(TrackingResponseDTO.from(service.finalizar(orderId)));
    }
}
