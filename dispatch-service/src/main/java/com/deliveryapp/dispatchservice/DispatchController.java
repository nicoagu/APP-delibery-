package com.deliveryapp.dispatchservice;

import com.deliveryapp.dispatchservice.config.RoleValidator;
import com.deliveryapp.dispatchservice.dto.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/dispatch")
public class DispatchController {

    private final DispatchService service;

    public DispatchController(DispatchService service) { this.service = service; }

    // Endpoint interno — llamado por order-service
    @PostMapping("/asignar")
    public ResponseEntity<DispatchResponseDTO> asignar(@RequestBody @Valid DispatchRequestDTO dto) {
        Dispatch d = service.asignar(dto.orderId(), dto.restaurantId(), dto.lat(), dto.lng());
        return ResponseEntity.status(HttpStatus.CREATED).body(DispatchResponseDTO.from(d));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<DispatchResponseDTO> getByOrderId(@PathVariable Long orderId,
                                                              HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "CLIENTE", "RESTAURANTE", "REPARTIDOR");
        return ResponseEntity.ok(DispatchResponseDTO.from(service.getByOrderId(orderId)));
    }

    @GetMapping
    public ResponseEntity<List<DispatchResponseDTO>> getAll(HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        return ResponseEntity.ok(service.getAll().stream().map(DispatchResponseDTO::from).toList());
    }

    @GetMapping("/pendientes")
    public ResponseEntity<List<DispatchResponseDTO>> getPendientes(HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        return ResponseEntity.ok(service.getPendientes().stream().map(DispatchResponseDTO::from).toList());
    }

    @PostMapping("/reintentar")
    public ResponseEntity<DispatchResponseDTO> reintentar(@RequestBody @Valid DispatchRequestDTO dto,
                                                            HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "RESTAURANTE");
        return ResponseEntity.ok(DispatchResponseDTO.from(
                service.reintentar(dto.orderId(), dto.restaurantId(), dto.lat(), dto.lng())));
    }
}
