package ar.edu.utn.frc.tup.ps.coreservice.services.impl;

import ar.edu.utn.frc.tup.ps.coreservice.dto.NotificacionCreateDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.UserInfoDTO;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Reserva;
import ar.edu.utn.frc.tup.ps.coreservice.services.NotificacionService;
import ar.edu.utn.frc.tup.ps.coreservice.services.ReservaNotificationService;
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

    private void crearNotificacion(String to, String asunto, String cuerpo, String tipo, Long usuarioId) {
        NotificacionCreateDTO dto = new NotificacionCreateDTO();
        dto.setDestinatario(to);
        dto.setAsunto(asunto);
        dto.setCuerpo(cuerpo);
        dto.setTipo(tipo);
        dto.setUsuarioId(usuarioId);
        dto.setEnviarAhora(true);
        notificacionService.crear(dto);
    }

    @Override
    public void sendConfirmacion(Reserva r) {
        String to = getEmail(r);
        String subject = "✔️ Confirmación de Reserva - LaDoctaParking";
        String html = """
            <h2>¡Tu reserva fue confirmada!</h2>
            <p><b>Inicio:</b> %s</p>
            <p><b>Fin:</b> %s</p>
            <p><b>Espacio:</b> %s</p>
            <p>Recordá llegar unos minutos antes para validar tu reserva en el estacionamiento.</p>
        """.formatted(FMT.format(r.getFechaInicio()), FMT.format(r.getFechaFin()),
                r.getEspacio() != null ? r.getEspacio().getCodigo() : "—");

        crearNotificacion(to, subject, html, "RESERVA_CONFIRMACION", r.getUsuarioId());
    }

    @Override
    public void sendCancelacion(Reserva r) {
        String to = getEmail(r);
        String subject = "❌ Reserva cancelada - LaDoctaParking";
        String html = """
            <h3>Reserva cancelada</h3>
            <p>Se canceló tu reserva del <b>%s</b>.</p>
            <p>Esperamos verte pronto.</p>
        """.formatted(FMT.format(r.getFechaInicio()));

        crearNotificacion(to, subject, html, "RESERVA_CANCELACION", r.getUsuarioId());
    }

    @Override
    public void sendRecordatorioDiaAnterior(Reserva r) {
        String to = getEmail(r);
        String subject = "⏰ Recordatorio: tu reserva es mañana - LaDoctaParking";
        String html = """
            <h3>Recordatorio</h3>
            <p>Mañana tenés una reserva activa:</p>
            <p><b>Inicio:</b> %s</p>
            <p><b>Fin:</b> %s</p>
            <p><b>Espacio:</b> %s</p>
            <p>Si no podés asistir, podés cancelarla desde la app.</p>
        """.formatted(FMT.format(r.getFechaInicio()), FMT.format(r.getFechaFin()),
                r.getEspacio() != null ? r.getEspacio().getCodigo() : "—");

        crearNotificacion(to, subject, html, "RESERVA_RECORDATORIO", r.getUsuarioId());
    }

    @Override
    public void sendRecordatorioProximo(Reserva r) {
        String to = getEmail(r);
        String subject = "🚗 Tu reserva inicia pronto - LaDoctaParking";
        String html = """
            <h3>¡Tu reserva inicia en 1 hora!</h3>
            <p><b>Inicio:</b> %s</p>
            <p><b>Espacio:</b> %s</p>
            <p>Te esperamos en LaDoctaParking.</p>
        """.formatted(FMT.format(r.getFechaInicio()),
                r.getEspacio() != null ? r.getEspacio().getCodigo() : "—");

        crearNotificacion(to, subject, html, "RESERVA_PROXIMA", r.getUsuarioId());
    }
}
