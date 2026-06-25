package com.deliveryapp.cartservice;

import com.deliveryapp.cartservice.config.RoleValidator;
import com.deliveryapp.cartservice.dto.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService service;

    public CartController(CartService service) { this.service = service; }

    @PostMapping("/{clienteId}/items")
    public ResponseEntity<CartResponseDTO> addItem(@PathVariable Long clienteId,
                                                    @RequestBody @Valid CartItemRequestDTO dto,
                                                    HttpServletRequest request) {
        RoleValidator.require(request, "CLIENTE", "ADMIN");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CartResponseDTO.from(service.addItem(clienteId, dto)));
    }

    @GetMapping("/{clienteId}")
    public ResponseEntity<CartResponseDTO> getCart(@PathVariable Long clienteId,
                                                    HttpServletRequest request) {
        RoleValidator.require(request, "CLIENTE", "ADMIN");
        return ResponseEntity.ok(CartResponseDTO.from(service.getByCliente(clienteId)));
    }

    @DeleteMapping("/{clienteId}/items/{cartItemId}")
    public ResponseEntity<Void> removeItem(@PathVariable Long clienteId, @PathVariable Long cartItemId,
                                            HttpServletRequest request) {
        RoleValidator.require(request, "CLIENTE", "ADMIN");
        service.removeItem(clienteId, cartItemId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{clienteId}")
    public ResponseEntity<Void> clearCart(@PathVariable Long clienteId, HttpServletRequest request) {
        RoleValidator.require(request, "CLIENTE", "ADMIN");
        service.clearCart(clienteId);
        return ResponseEntity.noContent().build();
    }
}
