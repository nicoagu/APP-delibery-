package com.deliveryapp.restaurantservice;

import com.deliveryapp.restaurantservice.config.RoleValidator;
import com.deliveryapp.restaurantservice.dto.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService service;

    public RestaurantController(RestaurantService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<RestaurantResponseDTO> create(@RequestBody @Valid RestaurantRequestDTO dto,
                                                         HttpServletRequest request) {
        RoleValidator.require(request, "RESTAURANTE", "ADMIN");
        Restaurant r = toEntity(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(RestaurantResponseDTO.from(service.create(r)));
    }

    @GetMapping
    public ResponseEntity<List<RestaurantResponseDTO>> getAll() {
        return ResponseEntity.ok(service.getAll().stream().map(RestaurantResponseDTO::from).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(RestaurantResponseDTO.from(service.getById(id)));
    }

    @GetMapping("/categoria/{categoria}")
    public ResponseEntity<List<RestaurantResponseDTO>> getByCategoria(@PathVariable String categoria) {
        return ResponseEntity.ok(service.getByCategoria(categoria).stream()
                .map(RestaurantResponseDTO::from).toList());
    }

    @GetMapping("/abiertos")
    public ResponseEntity<List<RestaurantResponseDTO>> getAbiertos() {
        return ResponseEntity.ok(service.getAbiertos().stream().map(RestaurantResponseDTO::from).toList());
    }

    @GetMapping("/owner/{ownerAuthUserId}")
    public ResponseEntity<RestaurantResponseDTO> getByOwner(@PathVariable Long ownerAuthUserId,
                                                             HttpServletRequest request) {
        RoleValidator.require(request, "RESTAURANTE", "ADMIN");
        return ResponseEntity.ok(RestaurantResponseDTO.from(service.getByOwner(ownerAuthUserId)));
    }

    @GetMapping("/exists/{id}")
    public ResponseEntity<Boolean> exists(@PathVariable Long id) {
        return ResponseEntity.ok(service.exists(id));
    }

    @GetMapping("/{id}/abierto")
    public ResponseEntity<Boolean> estaAbierto(@PathVariable Long id) {
        return ResponseEntity.ok(service.estaAbierto(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RestaurantResponseDTO> update(@PathVariable Long id,
                                                         @RequestBody @Valid RestaurantRequestDTO dto,
                                                         HttpServletRequest request) {
        RoleValidator.require(request, "RESTAURANTE", "ADMIN");
        return ResponseEntity.ok(RestaurantResponseDTO.from(service.update(id, toEntity(dto))));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<RestaurantResponseDTO> cambiarEstado(@PathVariable Long id,
                                                                @RequestParam Restaurant.Estado estado,
                                                                HttpServletRequest request) {
        RoleValidator.require(request, "RESTAURANTE", "ADMIN");
        return ResponseEntity.ok(RestaurantResponseDTO.from(service.cambiarEstado(id, estado)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    private Restaurant toEntity(RestaurantRequestDTO dto) {
        Restaurant r = new Restaurant();
        r.setOwnerAuthUserId(dto.ownerAuthUserId()); r.setNombre(dto.nombre());
        r.setCategoria(dto.categoria()); r.setDescripcion(dto.descripcion());
        r.setDireccion(dto.direccion()); r.setLatitud(dto.latitud()); r.setLongitud(dto.longitud());
        if (dto.radioCoberturaKm() != null) r.setRadioCoberturaKm(dto.radioCoberturaKm());
        r.setHoraApertura(dto.horaApertura()); r.setHoraCierre(dto.horaCierre());
        if (dto.costoEnvio() != null) r.setCostoEnvio(dto.costoEnvio());
        if (dto.pedidoMinimo() != null) r.setPedidoMinimo(dto.pedidoMinimo());
        return r;
    }
}
