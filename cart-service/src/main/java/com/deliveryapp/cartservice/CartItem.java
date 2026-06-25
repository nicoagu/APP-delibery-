package com.deliveryapp.cartservice;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "cart_items")
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "cart_id")
    @JsonIgnore
    private Cart cart;

    @Column(name = "menu_item_id", nullable = false)
    private Long menuItemId;

    @NotBlank
    private String nombreProducto;

    @Positive
    private Integer cantidad;

    @Positive
    private Double precioUnitario;

    private String notasEspeciales;   // "sin cebolla", "extra picante"

    public Double getSubtotal() {
        return cantidad != null && precioUnitario != null ? cantidad * precioUnitario : 0.0;
    }

    public Long getId() { return id; }
    public Cart getCart() { return cart; }
    public void setCart(Cart cart) { this.cart = cart; }
    public Long getMenuItemId() { return menuItemId; }
    public void setMenuItemId(Long menuItemId) { this.menuItemId = menuItemId; }
    public String getNombreProducto() { return nombreProducto; }
    public void setNombreProducto(String n) { this.nombreProducto = n; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    public Double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(Double p) { this.precioUnitario = p; }
    public String getNotasEspeciales() { return notasEspeciales; }
    public void setNotasEspeciales(String n) { this.notasEspeciales = n; }
}
