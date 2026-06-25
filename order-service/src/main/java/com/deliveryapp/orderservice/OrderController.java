package com.deliveryapp.orderservice;

import com.deliveryapp.orderservice.config.RoleValidator;
import com.deliveryapp.orderservice.dto.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<OrderResponseDTO> create(@RequestBody @Valid OrderRequestDTO dto,
                                                    @RequestParam(defaultValue = "2500") double costoEnvio,
                                                    HttpServletRequest request) {
        RoleValidator.require(request, "CLIENTE", "ADMIN");
        Order order = new Order();
        order.setClienteId(dto.clienteId());
        order.setRestaurantId(dto.restaurantId());
        order.setDireccionEntrega(dto.direccionEntrega());
        order.setLatitudEntrega(dto.latitudEntrega());
        order.setLongitudEntrega(dto.longitudEntrega());
        order.setNotasCliente(dto.notasCliente());

        List<OrderItem> items = dto.items().stream().map(i -> {
            OrderItem item = new OrderItem();
            item.setMenuItemId(i.menuItemId()); item.setNombreProducto(i.nombreProducto());
            item.setCantidad(i.cantidad()); item.setPrecioUnitario(i.precioUnitario());
            item.setNotasEspeciales(i.notasEspeciales());
            return item;
        }).collect(Collectors.toList());
        order.setItems(items);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(OrderResponseDTO.from(service.create(order, costoEnvio)));
    }

    @GetMapping
    public ResponseEntity<List<OrderResponseDTO>> getAll(HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        return ResponseEntity.ok(service.getAll().stream().map(OrderResponseDTO::from).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDTO> getById(@PathVariable Long id,
                                                     HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "CLIENTE", "RESTAURANTE", "REPARTIDOR");
        return ResponseEntity.ok(OrderResponseDTO.from(service.getById(id)));
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<OrderResponseDTO>> getByCliente(@PathVariable Long clienteId,
                                                                 HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "CLIENTE");
        return ResponseEntity.ok(service.getByCliente(clienteId).stream().map(OrderResponseDTO::from).toList());
    }

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<OrderResponseDTO>> getByRestaurant(@PathVariable Long restaurantId,
                                                                    HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "RESTAURANTE");
        return ResponseEntity.ok(service.getByRestaurant(restaurantId).stream().map(OrderResponseDTO::from).toList());
    }

    @GetMapping("/repartidor/{repartidorId}")
    public ResponseEntity<List<OrderResponseDTO>> getByRepartidor(@PathVariable Long repartidorId,
                                                                    HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "REPARTIDOR");
        return ResponseEntity.ok(service.getByRepartidor(repartidorId).stream().map(OrderResponseDTO::from).toList());
    }

    @PatchMapping("/{id}/aceptar")
    public ResponseEntity<OrderResponseDTO> aceptar(@PathVariable Long id, HttpServletRequest request) {
        RoleValidator.require(request, "RESTAURANTE", "ADMIN");
        return ResponseEntity.ok(OrderResponseDTO.from(service.aceptarRestaurante(id)));
    }

    @PatchMapping("/{id}/rechazar")
    public ResponseEntity<OrderResponseDTO> rechazar(@PathVariable Long id, @RequestParam String motivo,
                                                       HttpServletRequest request) {
        RoleValidator.require(request, "RESTAURANTE", "ADMIN");
        return ResponseEntity.ok(OrderResponseDTO.from(service.rechazarRestaurante(id, motivo)));
    }

    @PatchMapping("/{id}/listo")
    public ResponseEntity<OrderResponseDTO> marcarListo(@PathVariable Long id, HttpServletRequest request) {
        RoleValidator.require(request, "RESTAURANTE", "ADMIN");
        return ResponseEntity.ok(OrderResponseDTO.from(service.marcarListoParaRecoger(id)));
    }

    @PatchMapping("/{id}/asignar-repartidor")
    public ResponseEntity<OrderResponseDTO> asignarRepartidor(@PathVariable Long id,
                                                                @RequestParam Long repartidorId) {
        // Llamado internamente por dispatch-service
        return ResponseEntity.ok(OrderResponseDTO.from(service.asignarRepartidor(id, repartidorId)));
    }

    @PatchMapping("/{id}/en-camino")
    public ResponseEntity<OrderResponseDTO> enCamino(@PathVariable Long id, HttpServletRequest request) {
        RoleValidator.require(request, "REPARTIDOR", "ADMIN");
        return ResponseEntity.ok(OrderResponseDTO.from(service.marcarEnCamino(id)));
    }

    @PatchMapping("/{id}/entregado")
    public ResponseEntity<OrderResponseDTO> entregado(@PathVariable Long id, HttpServletRequest request) {
        RoleValidator.require(request, "REPARTIDOR", "ADMIN");
        return ResponseEntity.ok(OrderResponseDTO.from(service.marcarEntregado(id)));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<OrderResponseDTO> cancelar(@PathVariable Long id, HttpServletRequest request) {
        RoleValidator.require(request, "CLIENTE", "ADMIN");
        return ResponseEntity.ok(OrderResponseDTO.from(service.cancelar(id)));
    }
}
