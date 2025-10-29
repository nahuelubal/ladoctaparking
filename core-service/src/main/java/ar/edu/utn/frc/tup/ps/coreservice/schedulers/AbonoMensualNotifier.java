package ar.edu.utn.frc.tup.ps.coreservice.schedulers;
import ar.edu.utn.frc.tup.ps.coreservice.entities.AbonoMensual;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.AbonoMensualRepository;
import ar.edu.utn.frc.tup.ps.coreservice.services.EmailService;
import ar.edu.utn.frc.tup.ps.coreservice.services.impl.UserServiceClient;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AbonoMensualNotifier {

    private final AbonoMensualRepository abonoRepository;
    private final UserServiceClient userServiceClient;
    private final EmailService emailService;

    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** 🕘 Todos los días 9:00 → AVISO 7 días antes */
    @Scheduled(cron = "0 0 9 * * *", zone = "America/Argentina/Buenos_Aires")
    public void avisoSieteDias() { enviarAvisosDeVencimiento(7); }

    /** 🕘 Todos los días 9:05 → AVISO 1 día antes */
    @Scheduled(cron = "0 5 9 * * *", zone = "America/Argentina/Buenos_Aires")
    public void avisoUnDia() { enviarAvisosDeVencimiento(1); }

    private void enviarAvisosDeVencimiento(int diasAntes) {
        LocalDate fechaAviso = LocalDate.now().plusDays(diasAntes);

        // Consulta eficiente: solo ACTIVO que vencen en esa fecha
        List<AbonoMensual> proximosAVencer =
                abonoRepository.findByEstadoAndFechaFin(AbonoMensual.EstadoAbono.ACTIVO, fechaAviso);

        for (AbonoMensual abono : proximosAVencer) {
            var usuario = userServiceClient.obtenerUsuarioPorId(abono.getUsuarioId());
            if (usuario == null || usuario.getEmail() == null) continue;

            String asunto = (diasAntes == 1)
                    ? "⚠️ Tu abono vence mañana"
                    : "⏰ Tu abono vence en " + diasAntes + " días";

            String body = """
                <html>
                  <body style="font-family:Arial,sans-serif;">
                    <h2 style="color:#1565c0;">Aviso de vencimiento de abono mensual</h2>
                    <p>Hola %s,</p>
                    <p>Te recordamos que tu abono mensual vence el <b>%s</b>.</p>
                    <p>Para evitar interrupciones, podés renovarlo desde tu cuenta de LaDoctaParking.</p>
                    <hr/>
                    <p style="font-size:0.9em;color:gray;">Mensaje automático del sistema de notificaciones.</p>
                  </body>
                </html>
            """.formatted(usuario.getNombre(), abono.getFechaFin().format(DF));

            emailService.sendEmail(usuario.getEmail(), asunto, body);
        }
    }
}
