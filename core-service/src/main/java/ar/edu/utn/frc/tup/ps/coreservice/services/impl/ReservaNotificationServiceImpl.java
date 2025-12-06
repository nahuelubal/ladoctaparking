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

    private String obtenerEmail(Reserva r) {
        UserInfoDTO u = userClient.obtenerUsuarioPorId(r.getUsuarioId());

        if (u == null || u.getEmail() == null)
            throw new RuntimeException("No se pudo obtener el email del usuario");

        return u.getEmail();
    }

    private void enviarNotificacionHTML(
            String email,
            String asunto,
            String titulo,
            String descripcion,
            String contenido,
            String tipo,
            Long userId
    ) {

        String html = EmailTemplateUtil.plantillaLaDocta(
                titulo,
                descripcion,
                contenido
        );

        notificacionService.crear(
                NotificacionCreateDTO.builder()
                        .destinatario(email)
                        .asunto(asunto)
                        .cuerpo(html)
                        .tipo(tipo)
                        .usuarioId(userId)
                        .enviarAhora(true)
                        .build()
        );
    }


    @Override
    public void sendConfirmacion(Reserva r) {

        String email = obtenerEmail(r);

        String contenido = """
                <p><b>Inicio:</b> %s</p>
                <p><b>Fin:</b> %s</p>
                <p><b>Espacio:</b> %s</p>
                """.formatted(
                FMT.format(r.getFechaInicio()),
                FMT.format(r.getFechaFin()),
                r.getEspacio() != null ? r.getEspacio().getCodigo() : "—"
        );

        enviarNotificacionHTML(
                email,
                "✔️ Reserva confirmada - La Docta Parking",
                "Tu reserva fue confirmada",
                "Ya podés acercarte en el horario seleccionado.",
                contenido,
                "RESERVA_CONFIRMADA",
                r.getUsuarioId()
        );
    }


    @Override
    public void sendCancelacion(Reserva r) {

        String email = obtenerEmail(r);

        String contenido = """
                <p>Tu reserva programada para <b>%s</b> fue cancelada correctamente.</p>
                """.formatted(FMT.format(r.getFechaInicio()));

        enviarNotificacionHTML(
                email,
                "❌ Reserva cancelada",
                "Tu reserva fue cancelada",
                "Esperamos verte pronto nuevamente.",
                contenido,
                "RESERVA_CANCELADA",
                r.getUsuarioId()
        );
    }


    @Override
    public void sendRecordatorioDiaAnterior(Reserva r) {

        String email = obtenerEmail(r);

        String contenido = """
                <p><b>Inicio:</b> %s</p>
                <p><b>Fin:</b> %s</p>
                <p><b>Espacio:</b> %s</p>
                """.formatted(
                FMT.format(r.getFechaInicio()),
                FMT.format(r.getFechaFin()),
                r.getEspacio() != null ? r.getEspacio().getCodigo() : "—"
        );

        enviarNotificacionHTML(
                email,
                "⏰ Recordatorio de reserva",
                "Mañana tenés una reserva",
                "Podés cancelarla si no vas a asistir.",
                contenido,
                "RESERVA_RECORDATORIO_24H",
                r.getUsuarioId()
        );
    }


    @Override
    public void sendRecordatorioProximo(Reserva r) {

        String email = obtenerEmail(r);

        String contenido = """
                <p><b>Inicio:</b> %s</p>
                <p><b>Espacio:</b> %s</p>
                """.formatted(
                FMT.format(r.getFechaInicio()),
                r.getEspacio() != null ? r.getEspacio().getCodigo() : "—"
        );

        enviarNotificacionHTML(
                email,
                "🚗 Tu reserva inicia pronto",
                "Tu reserva comienza en 1 hora",
                "Te esperamos en La Docta Parking.",
                contenido,
                "RESERVA_RECORDATORIO_1H",
                r.getUsuarioId()
        );
    }
}
