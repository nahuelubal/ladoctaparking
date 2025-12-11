package ar.edu.utn.frc.tup.ps.coreservice.schedulers;

import ar.edu.utn.frc.tup.ps.coreservice.entities.Reserva;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.ReservaRepository;
import ar.edu.utn.frc.tup.ps.coreservice.services.ReservaNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.*;

@Component
@RequiredArgsConstructor
public class ReservaReminderScheduler {

    private final ReservaRepository reservaRepository;
    private final ReservaNotificationService notifService;

    /**
     * 📅 Recordatorio día anterior a las 09:00 (hora Córdoba)
     */
    @Scheduled(cron = "0 0 9 * * *", zone = "America/Argentina/Cordoba")
    public void enviarRecordatoriosDiaAnterior() {
        ZoneId zona = ZoneId.of("America/Argentina/Cordoba");
        LocalDate mañana = LocalDate.now(zona).plusDays(1);
        LocalDateTime desde = mañana.atStartOfDay();
        LocalDateTime hasta = mañana.atTime(23, 59, 59);

        var reservas = reservaRepository.findActivasEntre(desde, hasta);
        System.out.printf("📧 [Scheduler] Enviando recordatorios del día anterior (%d reservas)%n", reservas.size());

        for (Reserva r : reservas) {
            try {
                notifService.sendRecordatorioDiaAnterior(r);
            } catch (Exception e) {
                System.err.printf("⚠ No se pudo enviar recordatorio día anterior a %s: %s%n",
                        r.getUsuarioId(), e.getMessage());
            }
        }
    }

    /**
     * 🕐 Recordatorio 1 hora antes (revisa cada 10 min)
     */
    @Scheduled(cron = "0 */10 * * * *", zone = "America/Argentina/Cordoba")
    public void enviarRecordatoriosProximos() {
        ZoneId zona = ZoneId.of("America/Argentina/Cordoba");
        LocalDateTime ahora = LocalDateTime.now(zona);
        LocalDateTime desde = ahora.plusMinutes(50);
        LocalDateTime hasta = ahora.plusMinutes(70);

        var reservas = reservaRepository.findActivasEntre(desde, hasta);
        if (!reservas.isEmpty()) {
            System.out.printf("📧 [Scheduler] Enviando recordatorios 1h antes (%d reservas)%n", reservas.size());
        }

        for (Reserva r : reservas) {
            try {
                notifService.sendRecordatorioProximo(r);
            } catch (Exception e) {
                System.err.printf("⚠ No se pudo enviar recordatorio 1h antes a %s: %s%n",
                        r.getUsuarioId(), e.getMessage());
            }
        }
    }
}
