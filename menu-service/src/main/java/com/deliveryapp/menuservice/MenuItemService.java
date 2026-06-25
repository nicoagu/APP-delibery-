package com.deliveryapp.menuservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class MenuItemService {

    private static final Logger log = LoggerFactory.getLogger(MenuItemService.class);
    private final MenuItemRepository repo;

    public MenuItemService(MenuItemRepository repo) { this.repo = repo; }

    public MenuItem create(MenuItem item) {
        log.info("Creando ítem de menú: {} | restauranteId: {} | precio: {}",
                item.getNombre(), item.getRestaurantId(), item.getPrecio());
        MenuItem saved = repo.save(item);
        log.info("Ítem creado — id: {} | nombre: {}", saved.getId(), saved.getNombre());
        return saved;
    }

    public MenuItem getById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> {
                    log.warn("Ítem de menú no encontrado — id: {}", id);
                    return new RuntimeException("Ítem de menú no encontrado: " + id);
                });
    }

    public List<MenuItem> getByRestaurant(Long restaurantId) {
        return repo.findByRestaurantIdAndActivoTrue(restaurantId);
    }

    public List<MenuItem> getDisponiblesByRestaurant(Long restaurantId) {
        return repo.findByRestaurantIdAndDisponibleTrueAndActivoTrue(restaurantId);
    }

    public List<MenuItem> getByCategoria(Long restaurantId, String categoria) {
        return repo.findByRestaurantIdAndCategoriaAndActivoTrue(restaurantId, categoria);
    }

    public boolean isDisponible(Long id, Integer cantidad) {
        MenuItem item = getById(id);
        boolean ok = item.isDisponible() && item.getStockDiario() >= cantidad;
        log.debug("Disponibilidad ítem id: {} | solicitado: {} | stock: {} → {}",
                id, cantidad, item.getStockDiario(), ok ? "OK" : "INSUFICIENTE");
        return ok;
    }

    public MenuItem descontarStock(Long id, Integer cantidad) {
        MenuItem item = getById(id);
        if (item.getStockDiario() < cantidad) {
            log.warn("Stock insuficiente — ítem: {} | stock: {} | solicitado: {}",
                    item.getNombre(), item.getStockDiario(), cantidad);
            throw new RuntimeException("Stock insuficiente para: " + item.getNombre());
        }
        item.setStockDiario(item.getStockDiario() - cantidad);
        if (item.getStockDiario() == 0) item.setDisponible(false);
        MenuItem saved = repo.save(item);
        log.info("Stock descontado — ítem: {} | descontado: {} | restante: {}",
                item.getNombre(), cantidad, saved.getStockDiario());
        return saved;
    }

    public MenuItem cambiarDisponibilidad(Long id, boolean disponible) {
        MenuItem item = getById(id);
        item.setDisponible(disponible);
        MenuItem saved = repo.save(item);
        log.info("Disponibilidad cambiada — ítem: {} | disponible: {}", item.getNombre(), disponible);
        return saved;
    }

    public MenuItem update(Long id, MenuItem updated) {
        log.info("Actualizando ítem de menú id: {}", id);
        MenuItem item = getById(id);
        item.setNombre(updated.getNombre()); item.setDescripcion(updated.getDescripcion());
        item.setCategoria(updated.getCategoria()); item.setPrecio(updated.getPrecio());
        item.setImagenUrl(updated.getImagenUrl()); item.setStockDiario(updated.getStockDiario());
        MenuItem saved = repo.save(item);
        log.info("Ítem actualizado — id: {}", saved.getId());
        return saved;
    }

    public void delete(Long id) {
        log.info("Desactivando ítem de menú id: {}", id);
        MenuItem item = getById(id);
        item.setActivo(false);
        repo.save(item);
        log.info("Ítem desactivado — id: {}", id);
    }
}
