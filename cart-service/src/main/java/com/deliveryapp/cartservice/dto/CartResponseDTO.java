package com.deliveryapp.cartservice.dto;

import com.deliveryapp.cartservice.Cart;
import com.deliveryapp.cartservice.CartItem;
import java.util.List;

public record CartResponseDTO(
    Long id,
    Long clienteId,
    Long restaurantId,
    List<ItemDTO> items,
    Double total
) {
    public record ItemDTO(Long id, Long menuItemId, String nombreProducto,
                          Integer cantidad, Double precioUnitario, Double subtotal, String notasEspeciales) {}

    public static CartResponseDTO from(Cart cart) {
        List<ItemDTO> items = cart.getItems() == null ? List.of() :
            cart.getItems().stream().map(i -> new ItemDTO(
                i.getId(), i.getMenuItemId(), i.getNombreProducto(),
                i.getCantidad(), i.getPrecioUnitario(), i.getSubtotal(), i.getNotasEspeciales()
            )).toList();
        double total = items.stream().mapToDouble(CartResponseDTO.ItemDTO::subtotal).sum();
        return new CartResponseDTO(cart.getId(), cart.getClienteId(), cart.getRestaurantId(), items, total);
    }
}
