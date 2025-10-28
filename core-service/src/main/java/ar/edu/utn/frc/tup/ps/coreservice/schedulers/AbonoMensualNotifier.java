package ar.edu.utn.frc.tup.ps.coreservice.schedulers;

import ar.edu.utn.frc.tup.ps.coreservice.entities.AbonoMensual;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.AbonoMensualRepository;
import ar.edu.utn.frc.tup.ps.coreservice.services.EmailService;
import ar.edu.utn.frc.tup.ps.coreservice.services.impl.UserServiceClient;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AbonoMensualNotifier {

    private final AbonoMensualRepository abonoRepository;
    private final UserServiceClient userServiceClient;
    private final EmailService emailService;

    // 🕒 Ejecuta todos los días a las 9 AM
    @Scheduled(cron = "0 0 9 * * *", zone = "America/Argentina/Buenos_Aires")
    public void enviarAvisosDeVencimiento() {
        LocalDate hoy = LocalDate.now();
        LocalDate fechaAviso = hoy.plusDays(3);

        List<AbonoMensual> proximosAVencer = abonoRepository.findByEstadoAndFechaFin(fechaAviso, "ACTIVO");

        for (AbonoMensual abono : proximosAVencer) {
            var usuario = userServiceClient.obtenerUsuarioPorId(abono.getUsuarioId());
            if (usuario != null && usuario.getEmail() != null) {

                String body = String.format("""
                    <html>
                        <body style="font-family:Arial,sans-serif;">
                            <h2 style="color:#1565c0;">Aviso de vencimiento de abono mensual</h2>
                            <p>Hola %s,</p>
                            <p>Te recordamos que tu abono mensual de estacionamiento vence el <b>%s</b>.</p>
                            <p>Para evitar interrupciones, podés renovarlo ingresando en tu cuenta de LaDoctaParking.</p>
                            <hr/>
                            <p style="font-size:0.9em;color:gray;">
                                Este mensaje fue enviado automáticamente por el sistema de notificaciones.
                            </p>
                        </body>
                    </html>
                    """,
                        usuario.getNombre(),
                        abono.getFechaFin()
                );

                emailService.sendEmail(
                        usuario.getEmail(),
                        "Recordatorio: vencimiento de tu abono mensual",
                        body
                );
            }
        }
    }
}
