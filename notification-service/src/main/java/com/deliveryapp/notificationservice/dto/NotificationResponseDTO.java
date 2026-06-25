package com.deliveryapp.notificationservice.dto;

import com.deliveryapp.notificationservice.Notification;
import java.time.LocalDateTime;

public record NotificationResponseDTO(
    Long id, Long usuarioId, String tipo, String mensaje,
    Notification.Estado estado, Notification.Canal canal,
    LocalDateTime fechaCreacion, LocalDateTime fechaEnvio
) {
    public static NotificationResponseDTO from(Notification n) {
        return new NotificationResponseDTO(n.getId(), n.getUsuarioId(), n.getTipo(), n.getMensaje(),
            n.getEstado(), n.getCanal(), n.getFechaCreacion(), n.getFechaEnvio());
    }
}
