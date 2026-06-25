package com.deliveryapp.notificationservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final NotificationRepository repo;

    public NotificationService(NotificationRepository repo) { this.repo = repo; }

    public Notification create(Notification n) {
        log.info("Creando notificación — usuarioId: {} | tipo: {}", n.getUsuarioId(), n.getTipo());
        Notification saved = repo.save(n);
        saved.setEstado(Notification.Estado.ENVIADA);
        saved.setFechaEnvio(LocalDateTime.now());
        saved = repo.save(saved);
        log.info("Notificación enviada — id: {} | canal: {}", saved.getId(), saved.getCanal());
        return saved;
    }

    public List<Notification> getByUsuario(Long usuarioId) {
        return repo.findByUsuarioIdOrderByFechaCreacionDesc(usuarioId);
    }

    public long countNoLeidas(Long usuarioId) {
        return repo.countByUsuarioIdAndEstado(usuarioId, Notification.Estado.ENVIADA);
    }

    public Notification marcarLeida(Long id) {
        Notification n = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Notificación no encontrada: " + id));
        n.setEstado(Notification.Estado.LEIDA);
        return repo.save(n);
    }

    public List<Notification> getAll() { return repo.findAll(); }
}
