package com.deliveryapp.menuservice.dto;

import com.deliveryapp.menuservice.MenuItem;

public record MenuItemResponseDTO(
    Long id,
    Long restaurantId,
    String nombre,
    String descripcion,
    String categoria,
    Double precio,
    String imagenUrl,
    Integer stockDiario,
    boolean disponible
) {
    public static MenuItemResponseDTO from(MenuItem m) {
        return new MenuItemResponseDTO(m.getId(), m.getRestaurantId(), m.getNombre(),
            m.getDescripcion(), m.getCategoria(), m.getPrecio(), m.getImagenUrl(),
            m.getStockDiario(), m.isDisponible());
    }
}
