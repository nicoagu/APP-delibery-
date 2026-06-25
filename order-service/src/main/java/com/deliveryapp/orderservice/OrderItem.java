package com.deliveryapp.orderservice;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "order_id")
    @JsonIgnore
    private Order order;

    @Column(name = "menu_item_id", nullable = false)
    private Long menuItemId;

    @NotBlank
    private String nombreProducto;

    @Positive
    private Integer cantidad;

    @Positive
    private Double precioUnitario;

    private Double subtotal;

    private String notasEspeciales;

    @PrePersist @PreUpdate
    public void calcular() { this.subtotal = cantidad * precioUnitario; }

    public Long getId() { return id; }
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
    public Long getMenuItemId() { return menuItemId; }
    public void setMenuItemId(Long menuItemId) { this.menuItemId = menuItemId; }
    public String getNombreProducto() { return nombreProducto; }
    public void setNombreProducto(String n) { this.nombreProducto = n; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    public Double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(Double p) { this.precioUnitario = p; }
    public Double getSubtotal() { return subtotal; }
    public String getNotasEspeciales() { return notasEspeciales; }
    public void setNotasEspeciales(String n) { this.notasEspeciales = n; }
}
