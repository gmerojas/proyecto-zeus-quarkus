package org.acme.amazon.cart.firebase;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/notificaciones")
@Produces(MediaType.TEXT_PLAIN)
@Consumes(MediaType.APPLICATION_JSON)
public class NotificationResource {

    @Inject
    PushNotificationService service;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public String enviar(NotificacionDTO dto) {
        return service.sendNotification(dto.token(), dto.titulo(), dto.mensaje());
    }

    public record NotificacionDTO(String token, String titulo, String mensaje) {}

    @POST
    @Path("/lote")
    public String enviarEnLote(NotificacionBatchDTO dto) {
        var response = service.sendNotificationToMany(dto.tokens(), dto.titulo(), dto.mensaje());
        return "Enviadas: " + response.getSuccessCount() + " | Fallidas: " + response.getFailureCount();
    }

    public record NotificacionBatchDTO(List<String> tokens, String titulo, String mensaje) {}

    @POST
    @Path("/topic")
    public String enviarATodos(NotificacionTopicDTO dto) {
        return service.sendToTopic(dto.topic(), dto.titulo(), dto.mensaje());
    }

    public record NotificacionTopicDTO(String topic, String titulo, String mensaje) {}
}