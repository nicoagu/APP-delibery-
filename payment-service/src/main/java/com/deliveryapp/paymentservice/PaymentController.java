package com.deliveryapp.paymentservice;

import com.deliveryapp.paymentservice.config.RoleValidator;
import com.deliveryapp.paymentservice.dto.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) { this.service = service; }

    // Endpoint interno — llamado por order-service, retorna boolean simple
    @PostMapping("/cobrar")
    public ResponseEntity<Boolean> cobrar(@RequestBody @Valid PaymentRequestDTO dto) {
        Payment payment = service.cobrar(dto.orderId(), dto.clienteId(), dto.monto());
        return ResponseEntity.ok(payment.getEstado() == Payment.Estado.APROBADO);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponseDTO> getById(@PathVariable Long id, HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "CLIENTE");
        return ResponseEntity.ok(PaymentResponseDTO.from(service.getById(id)));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<PaymentResponseDTO> getByOrderId(@PathVariable Long orderId, HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "CLIENTE", "RESTAURANTE");
        return ResponseEntity.ok(PaymentResponseDTO.from(service.getByOrderId(orderId)));
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<PaymentResponseDTO>> getByCliente(@PathVariable Long clienteId,
                                                                    HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "CLIENTE");
        return ResponseEntity.ok(service.getByCliente(clienteId).stream().map(PaymentResponseDTO::from).toList());
    }

    @GetMapping
    public ResponseEntity<List<PaymentResponseDTO>> getAll(HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        return ResponseEntity.ok(service.getAll().stream().map(PaymentResponseDTO::from).toList());
    }

    @PatchMapping("/order/{orderId}/reembolsar")
    public ResponseEntity<PaymentResponseDTO> reembolsar(@PathVariable Long orderId, HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        return ResponseEntity.ok(PaymentResponseDTO.from(service.reembolsar(orderId)));
    }
}
