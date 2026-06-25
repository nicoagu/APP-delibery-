package com.deliveryapp.restaurantservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.time.LocalTime;
import java.util.List;

@Service
public class RestaurantService {

    private static final Logger log = LoggerFactory.getLogger(RestaurantService.class);
    private final RestaurantRepository repo;

    public RestaurantService(RestaurantRepository repo) { this.repo = repo; }

    public Restaurant create(Restaurant r) {
        log.info("Creando restaurante: {} | categoría: {} | ownerId: {}",
                r.getNombre(), r.getCategoria(), r.getOwnerAuthUserId());
        if (repo.findByOwnerAuthUserId(r.getOwnerAuthUserId()).isPresent()) {
            log.warn("El usuario {} ya tiene un restaurante registrado", r.getOwnerAuthUserId());
            throw new RuntimeException("Este usuario ya tiene un restaurante registrado");
        }
        Restaurant saved = repo.save(r);
        log.info("Restaurante creado — id: {} | nombre: {}", saved.getId(), saved.getNombre());
        return saved;
    }

    public Restaurant getById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> {
                    log.warn("Restaurante no encontrado — id: {}", id);
                    return new RuntimeException("Restaurante no encontrado: " + id);
                });
    }

    public List<Restaurant> getAll() { return repo.findByActivoTrue(); }

    public List<Restaurant> getByCategoria(String categoria) {
        return repo.findByCategoriaAndActivoTrue(categoria);
    }

    public Restaurant getByOwner(Long ownerAuthUserId) {
        return repo.findByOwnerAuthUserId(ownerAuthUserId)
                .orElseThrow(() -> new RuntimeException("No tienes un restaurante registrado"));
    }

    public List<Restaurant> getAbiertos() {
        return repo.findByEstadoAndActivoTrue(Restaurant.Estado.ABIERTO);
    }

    public Restaurant cambiarEstado(Long id, Restaurant.Estado estado) {
        log.info("Cambiando estado restaurante id: {} → {}", id, estado);
        Restaurant r = getById(id);
        r.setEstado(estado);
        Restaurant saved = repo.save(r);
        log.info("Estado actualizado — restaurante: {} | nuevo estado: {}", saved.getNombre(), estado);
        return saved;
    }

    public boolean estaAbierto(Long id) {
        Restaurant r = getById(id);
        if (r.getEstado() != Restaurant.Estado.ABIERTO) return false;
        if (r.getHoraApertura() == null || r.getHoraCierre() == null) return true;
        LocalTime now = LocalTime.now();
        return !now.isBefore(r.getHoraApertura()) && !now.isAfter(r.getHoraCierre());
    }

    public Restaurant update(Long id, Restaurant updated) {
        log.info("Actualizando restaurante id: {}", id);
        Restaurant r = getById(id);
        r.setNombre(updated.getNombre()); r.setCategoria(updated.getCategoria());
        r.setDescripcion(updated.getDescripcion()); r.setDireccion(updated.getDireccion());
        r.setLatitud(updated.getLatitud()); r.setLongitud(updated.getLongitud());
        r.setRadioCoberturaKm(updated.getRadioCoberturaKm());
        r.setHoraApertura(updated.getHoraApertura()); r.setHoraCierre(updated.getHoraCierre());
        r.setCostoEnvio(updated.getCostoEnvio()); r.setPedidoMinimo(updated.getPedidoMinimo());
        Restaurant saved = repo.save(r);
        log.info("Restaurante actualizado — id: {}", saved.getId());
        return saved;
    }

    public void delete(Long id) {
        log.info("Desactivando restaurante id: {}", id);
        Restaurant r = getById(id);
        r.setActivo(false);
        repo.save(r);
        log.info("Restaurante desactivado — id: {}", id);
    }

    public boolean exists(Long id) { return repo.existsById(id); }
}
