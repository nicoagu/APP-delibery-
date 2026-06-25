package com.deliveryapp.userservice;

import com.deliveryapp.userservice.config.RoleValidator;
import com.deliveryapp.userservice.dto.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserProfileController {

    private final UserProfileService service;

    public UserProfileController(UserProfileService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<UserProfileResponseDTO> create(@RequestBody @Valid UserProfileRequestDTO dto) {
        UserProfile p = toEntity(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(UserProfileResponseDTO.from(service.create(p)));
    }

    @GetMapping
    public ResponseEntity<List<UserProfileResponseDTO>> getAll(HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        return ResponseEntity.ok(service.getAll().stream().map(UserProfileResponseDTO::from).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserProfileResponseDTO> getById(@PathVariable Long id,
                                                           HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "CLIENTE", "REPARTIDOR", "RESTAURANTE");
        return ResponseEntity.ok(UserProfileResponseDTO.from(service.getById(id)));
    }

    @GetMapping("/auth/{authUserId}")
    public ResponseEntity<UserProfileResponseDTO> getByAuthUserId(@PathVariable Long authUserId,
                                                                    HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "CLIENTE", "REPARTIDOR", "RESTAURANTE");
        return ResponseEntity.ok(UserProfileResponseDTO.from(service.getByAuthUserId(authUserId)));
    }

    @GetMapping("/role/{role}")
    public ResponseEntity<List<UserProfileResponseDTO>> getByRole(@PathVariable UserProfile.Role role,
                                                                    HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        return ResponseEntity.ok(service.getByRole(role).stream().map(UserProfileResponseDTO::from).toList());
    }

    @GetMapping("/repartidores/disponibles")
    public ResponseEntity<List<UserProfileResponseDTO>> getRepartidoresDisponibles(HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "RESTAURANTE");
        return ResponseEntity.ok(service.getRepartidoresDisponibles().stream()
                .map(UserProfileResponseDTO::from).toList());
    }

    @GetMapping("/exists/{id}")
    public ResponseEntity<Boolean> exists(@PathVariable Long id) {
        return ResponseEntity.ok(service.exists(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserProfileResponseDTO> update(@PathVariable Long id,
                                                          @RequestBody @Valid UserProfileRequestDTO dto,
                                                          HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "CLIENTE", "REPARTIDOR", "RESTAURANTE");
        return ResponseEntity.ok(UserProfileResponseDTO.from(service.update(id, toEntity(dto))));
    }

    @PatchMapping("/{id}/disponibilidad")
    public ResponseEntity<UserProfileResponseDTO> cambiarDisponibilidad(@PathVariable Long id,
                                                                          @RequestParam boolean disponible,
                                                                          HttpServletRequest request) {
        RoleValidator.require(request, "REPARTIDOR", "ADMIN");
        return ResponseEntity.ok(UserProfileResponseDTO.from(service.cambiarDisponibilidad(id, disponible)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    private UserProfile toEntity(UserProfileRequestDTO dto) {
        UserProfile p = new UserProfile();
        p.setAuthUserId(dto.authUserId()); p.setNombres(dto.nombres()); p.setApellidos(dto.apellidos());
        p.setTelefono(dto.telefono()); p.setDireccion(dto.direccion());
        p.setLatitud(dto.latitud()); p.setLongitud(dto.longitud());
        p.setRole(dto.role()); p.setVehiculo(dto.vehiculo()); p.setPlacaVehiculo(dto.placaVehiculo());
        return p;
    }
}
