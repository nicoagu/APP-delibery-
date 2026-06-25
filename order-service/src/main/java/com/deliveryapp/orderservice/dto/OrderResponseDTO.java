package com.deliveryapp.orderservice.dto;

import com.deliveryapp.orderservice.Order;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponseDTO(
    Long id,
    String numeroOrden,
    Long clienteId,
    Long restaurantId,
    Long repartidorId,
    String direccionEntrega,
    Double subtotal,
    Double costoEnvio,
    Double total,
    Order.Estado estado,
    String notasCliente,
    LocalDateTime fechaCreacion,
    LocalDateTime fechaEntregaEstimada,
    LocalDateTime fechaEntregaReal,
    List<ItemDTO> items
) {
    public record ItemDTO(Long menuItemId, String nombreProducto, Integer cantidad,
                          Double precioUnitario, Double subtotal, String notasEspeciales) {}

    public static OrderResponseDTO from(Order o) {
        List<ItemDTO> items = o.getItems() == null ? List.of() :
            o.getItems().stream().map(i -> new ItemDTO(i.getMenuItemId(), i.getNombreProducto(),
                i.getCantidad(), i.getPrecioUnitario(), i.getSubtotal(), i.getNotasEspeciales())).toList();
        return new OrderResponseDTO(o.getId(), o.getNumeroOrden(), o.getClienteId(), o.getRestaurantId(),
            o.getRepartidorId(), o.getDireccionEntrega(), o.getSubtotal(), o.getCostoEnvio(), o.getTotal(),
            o.getEstado(), o.getNotasCliente(), o.getFechaCreacion(), o.getFechaEntregaEstimada(),
            o.getFechaEntregaReal(), items);
    }
}
