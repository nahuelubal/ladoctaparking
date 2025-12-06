package ar.edu.utn.frc.tup.ps.coreservice.services.impl;

import ar.edu.utn.frc.tup.ps.coreservice.dto.NotificacionCreateDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.UserInfoDTO;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Reserva;
import ar.edu.utn.frc.tup.ps.coreservice.services.NotificacionService;
import ar.edu.utn.frc.tup.ps.coreservice.services.ReservaNotificationService;
import ar.edu.utn.frc.tup.ps.coreservice.utils.EmailTemplateUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class ReservaNotificationServiceImpl implements ReservaNotificationService {

    private final NotificacionService notificacionService;
    private final UserServiceClient userClient;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private String getEmail(Reserva r) {
        UserInfoDTO u = userClient.obtenerUsuarioPorId(r.getUsuarioId());
        if (u == null || u.getEmail() == null)
            throw new RuntimeException("No se pudo obtener el email del usuario");
        return u.getEmail();
    }

    private void crearNotificacionHTML(String to, String asunto, String titulo, String descripcion, String contenido, String tipo, Long usuarioId) {

        String html = EmailTemplateUtil.plantillaLaDocta(
                titulo,
                descripcion,
                contenido
        );

        NotificacionCreateDTO dto = NotificacionCreateDTO.builder()
                .destinatario(to)
                .asunto(asunto)
                .cuerpo(html)
                .tipo(tipo)
                .usuarioId(usuarioId)
                .enviarAhora(true)
                .build();

        notificacionService.crear(dto);
    }

    @Override
    public void sendConfirmacion(Reserva r) {
        String to = getEmail(r);

        String contenido = """
                <p><b>Inicio:</b> %s</p>
                <p><b>Fin:</b> %s</p>
                <p><b>Espacio:</b> %s</p>
                """.formatted(
                FMT.format(r.getFechaInicio()),
                FMT.format(r.getFechaFin()),
                r.getEspacio() != null ? r.getEspacio().getCodigo() : "—"
        );

        crearNotificacionHTML(
                to,
                "✔️ Confirmación de Reserva - La Docta Parking",
                "¡Tu reserva fue confirmada!",
                "Ya podés acercarte en el horario reservado.",
                contenido,
                "RESERVA_CONFIRMACION",
                r.getUsuarioId()
        );
    }

    @Override
    public void sendCancelacion(Reserva r) {
        String to = getEmail(r);

        String contenido = """
                <p>Se canceló tu reserva del <b>%s</b>.</p>
                <p>Esperamos verte pronto.</p>
                """.formatted(FMT.format(r.getFechaInicio()));

        crearNotificacionHTML(
                to,
                "❌ Reserva cancelada - La Docta Parking",
                "Reserva cancelada",
                "La reserva fue cancelada correctamente.",
                contenido,
                "RESERVA_CANCELACION",
                r.getUsuarioId()
        );
    }

    @Override
    public void sendRecordatorioDiaAnterior(Reserva r) {
        String to = getEmail(r);

        String contenido = """
                <p><b>Inicio:</b> %s</p>
                <p><b>Fin:</b> %s</p>
                <p><b>Espacio:</b> %s</p>
                """.formatted(
                FMT.format(r.getFechaInicio()),
                FMT.format(r.getFechaFin()),
                r.getEspacio() != null ? r.getEspacio().getCodigo() : "—"
        );

        crearNotificacionHTML(
                to,
                "⏰ Recordatorio: tu reserva es mañana",
                "Mañana tenés una reserva activa",
                "Recordá que podés cancelarla desde el sistema si no vas a asistir.",
                contenido,
                "RESERVA_RECORDATORIO",
                r.getUsuarioId()
        );
    }

    @Override
    public void sendRecordatorioProximo(Reserva r) {
        String to = getEmail(r);

        String contenido = """
                <p><b>Inicio:</b> %s</p>
                <p><b>Espacio:</b> %s</p>
                """.formatted(
                FMT.format(r.getFechaInicio()),
                r.getEspacio() != null ? r.getEspacio().getCodigo() : "—"
        );

        crearNotificacionHTML(
                to,
                "🚗 Tu reserva inicia pronto",
                "¡Tu reserva inicia en 1 hora!",
                "Te esperamos en La Docta Parking.",
                contenido,
                "RESERVA_PROXIMA",
                r.getUsuarioId()
        );
    }
}
