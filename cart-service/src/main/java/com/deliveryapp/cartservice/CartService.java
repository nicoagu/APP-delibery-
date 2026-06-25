package com.deliveryapp.cartservice;

import com.deliveryapp.cartservice.dto.CartItemRequestDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import java.time.LocalDateTime;
import java.util.ArrayList;

@Service
public class CartService {

    private static final Logger log = LoggerFactory.getLogger(CartService.class);
    private final CartRepository repo;
    private final WebClient menuClient;

    public CartService(CartRepository repo, WebClient.Builder builder) {
        this.repo = repo;
        this.menuClient = builder.baseUrl("http://localhost:8084").build();
    }

    public Cart getOrCreateCart(Long clienteId) {
        return repo.findByClienteId(clienteId).orElseGet(() -> {
            log.info("Creando carrito nuevo para clienteId: {}", clienteId);
            Cart cart = new Cart();
            cart.setClienteId(clienteId);
            cart.setItems(new ArrayList<>());
            return repo.save(cart);
        });
    }

    public Cart addItem(Long clienteId, CartItemRequestDTO dto) {
        log.info("Agregando ítem al carrito — clienteId: {} | menuItemId: {} | cantidad: {}",
                clienteId, dto.menuItemId(), dto.cantidad());

        MenuItemInfo info = obtenerInfoMenuItem(dto.menuItemId(), dto.cantidad());

        Cart cart = getOrCreateCart(clienteId);

        if (cart.getItems() == null) cart.setItems(new ArrayList<>());

        // Regla: todos los ítems del carrito deben ser del mismo restaurante
        if (!cart.getItems().isEmpty() && cart.getRestaurantId() != null
                && !cart.getRestaurantId().equals(info.restaurantId())) {
            log.warn("Conflicto de restaurante en carrito — clienteId: {} | actual: {} | nuevo: {}",
                    clienteId, cart.getRestaurantId(), info.restaurantId());
            throw new RuntimeException(
                "Tu carrito ya tiene productos de otro restaurante. Vacíalo primero o termina ese pedido.");
        }
        cart.setRestaurantId(info.restaurantId());

        CartItem item = new CartItem();
        item.setCart(cart);
        item.setMenuItemId(dto.menuItemId());
        item.setNombreProducto(info.nombre());
        item.setCantidad(dto.cantidad());
        item.setPrecioUnitario(info.precio());
        item.setNotasEspeciales(dto.notasEspeciales());
        cart.getItems().add(item);
        cart.setFechaActualizacion(LocalDateTime.now());

        Cart saved = repo.save(cart);
        log.info("Ítem agregado al carrito — clienteId: {} | producto: {}", clienteId, info.nombre());
        return saved;
    }

    private MenuItemInfo obtenerInfoMenuItem(Long menuItemId, Integer cantidad) {
        try {
            Boolean disponible = menuClient.get()
                    .uri("/api/menu/disponible/" + menuItemId + "?cantidad=" + cantidad)
                    .retrieve().bodyToMono(Boolean.class)
                    .onErrorReturn(WebClientResponseException.class, false)
                    .onErrorReturn(Exception.class, false)
                    .block();

            if (!Boolean.TRUE.equals(disponible)) {
                log.warn("Producto no disponible o sin stock — menuItemId: {}", menuItemId);
                throw new RuntimeException("Producto no disponible o sin stock suficiente");
            }

            var menuItemData = menuClient.get()
                    .uri("/api/menu/" + menuItemId)
                    .retrieve().bodyToMono(java.util.Map.class)
                    .block();

            return new MenuItemInfo(
                ((Number) menuItemData.get("restaurantId")).longValue(),
                (String) menuItemData.get("nombre"),
                ((Number) menuItemData.get("precio")).doubleValue()
            );
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("Menu-service no disponible: {}", e.getMessage());
            throw new RuntimeException("No se pudo verificar el producto. Intenta nuevamente.");
        }
    }

    public Cart getByCliente(Long clienteId) {
        return repo.findByClienteId(clienteId)
                .orElseThrow(() -> new RuntimeException("El carrito está vacío"));
    }

    public void removeItem(Long clienteId, Long cartItemId) {
        log.info("Eliminando ítem {} del carrito de clienteId: {}", cartItemId, clienteId);
        Cart cart = getByCliente(clienteId);
        cart.getItems().removeIf(i -> i.getId().equals(cartItemId));
        if (cart.getItems().isEmpty()) cart.setRestaurantId(null);
        repo.save(cart);
    }

    public void clearCart(Long clienteId) {
        log.info("Vaciando carrito de clienteId: {}", clienteId);
        Cart cart = getByCliente(clienteId);
        cart.getItems().clear();
        cart.setRestaurantId(null);
        repo.save(cart);
    }

    private record MenuItemInfo(Long restaurantId, String nombre, Double precio) {}
}
