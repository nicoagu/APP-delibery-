package com.deliveryapp.menuservice;

import com.deliveryapp.menuservice.config.RoleValidator;
import com.deliveryapp.menuservice.dto.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/menu")
public class MenuItemController {

    private final MenuItemService service;

    public MenuItemController(MenuItemService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<MenuItemResponseDTO> create(@RequestBody @Valid MenuItemRequestDTO dto,
                                                       HttpServletRequest request) {
        RoleValidator.require(request, "RESTAURANTE", "ADMIN");
        MenuItem item = toEntity(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(MenuItemResponseDTO.from(service.create(item)));
    }

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<MenuItemResponseDTO>> getByRestaurant(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(service.getByRestaurant(restaurantId).stream()
                .map(MenuItemResponseDTO::from).toList());
    }

    @GetMapping("/restaurant/{restaurantId}/disponibles")
    public ResponseEntity<List<MenuItemResponseDTO>> getDisponibles(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(service.getDisponiblesByRestaurant(restaurantId).stream()
                .map(MenuItemResponseDTO::from).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MenuItemResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(MenuItemResponseDTO.from(service.getById(id)));
    }

    // Endpoints internos consumidos por cart-service/order-service — sin validación de rol
    @GetMapping("/exists/{id}")
    public ResponseEntity<Boolean> exists(@PathVariable Long id) {
        try { service.getById(id); return ResponseEntity.ok(true); }
        catch (RuntimeException e) { return ResponseEntity.ok(false); }
    }

    @GetMapping("/disponible/{id}")
    public ResponseEntity<Boolean> isDisponible(@PathVariable Long id, @RequestParam Integer cantidad) {
        return ResponseEntity.ok(service.isDisponible(id, cantidad));
    }

    @PatchMapping("/descontar/{id}")
    public ResponseEntity<MenuItemResponseDTO> descontar(@PathVariable Long id, @RequestParam Integer cantidad) {
        return ResponseEntity.ok(MenuItemResponseDTO.from(service.descontarStock(id, cantidad)));
    }

    @PatchMapping("/{id}/disponibilidad")
    public ResponseEntity<MenuItemResponseDTO> cambiarDisponibilidad(@PathVariable Long id,
                                                                       @RequestParam boolean disponible,
                                                                       HttpServletRequest request) {
        RoleValidator.require(request, "RESTAURANTE", "ADMIN");
        return ResponseEntity.ok(MenuItemResponseDTO.from(service.cambiarDisponibilidad(id, disponible)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MenuItemResponseDTO> update(@PathVariable Long id,
                                                       @RequestBody @Valid MenuItemRequestDTO dto,
                                                       HttpServletRequest request) {
        RoleValidator.require(request, "RESTAURANTE", "ADMIN");
        return ResponseEntity.ok(MenuItemResponseDTO.from(service.update(id, toEntity(dto))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        RoleValidator.require(request, "RESTAURANTE", "ADMIN");
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    private MenuItem toEntity(MenuItemRequestDTO dto) {
        MenuItem item = new MenuItem();
        item.setRestaurantId(dto.restaurantId()); item.setNombre(dto.nombre());
        item.setDescripcion(dto.descripcion()); item.setCategoria(dto.categoria());
        item.setPrecio(dto.precio()); item.setImagenUrl(dto.imagenUrl());
        if (dto.stockDiario() != null) item.setStockDiario(dto.stockDiario());
        return item;
    }
}
