package ar.edu.utn.frc.tup.ps.coreservice.services.impl;

import ar.edu.utn.frc.tup.ps.coreservice.entities.AbonoMensual;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.AbonoMensualRepository;
import ar.edu.utn.frc.tup.ps.coreservice.services.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AbonoReminderService {

    private final AbonoMensualRepository abonoMensualRepository;
    private final EmailService emailService;
    private final UserServiceClient userServiceClient;

    // 🔹 Todos los días a las 8:00 AM

    //TODO: implementar correctamente cuando tengamos el mensual
    @Scheduled(cron = "0 0 8 * * *", zone = "America/Argentina/Buenos_Aires")
    public void enviarRecordatorios() {
        LocalDate hoy = LocalDate.now();
        List<AbonoMensual> abonos = abonoMensualRepository.findAll();

        for (AbonoMensual abono : abonos) {
            LocalDate fin = abono.getFechaFin();
            long diasRestantes = java.time.temporal.ChronoUnit.DAYS.between(hoy, fin);

            String email = userServiceClient.obtenerEmailUsuario(abono.getUsuarioId());
            String nombre = userServiceClient.obtenerNombreUsuario(abono.getUsuarioId());

            if (diasRestantes == 7) {
                emailService.sendEmail(
                        email,
                        "⏰ Tu abono vence en 7 días",
                        "<p>Hola " + nombre + ",</p>" +
                                "<p>Tu abono mensual vence el <b>" + fin + "</b>.</p>"
                );
            } else if (diasRestantes == 1) {
                emailService.sendEmail(
                        email,
                        "⚠️ Tu abono vence mañana",
                        "<p>Hola " + nombre + ",</p>" +
                                "<p>Tu abono mensual vence mañana (<b>" + fin + "</b>).</p>"
                );
            } else if (diasRestantes == 0) {
                emailService.sendEmail(
                        email,
                        "❌ Tu abono ha vencido",
                        "<p>Hola " + nombre + ",</p>" +
                                "<p>Tu abono mensual ha expirado. Renovalo para seguir disfrutando de tu espacio.</p>"
                );
            }
        }
    }
}
