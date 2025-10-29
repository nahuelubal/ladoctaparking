package ar.edu.utn.frc.tup.ps.coreservice.schedulers;
import ar.edu.utn.frc.tup.ps.coreservice.entities.AbonoMensual;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.AbonoMensualRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AbonoMensualExpiryJob {

    private static final Logger log = LoggerFactory.getLogger(AbonoMensualExpiryJob.class);
    private final AbonoMensualRepository abonoRepository;

    /** 🕘 Todos los días 9:10 → marca ACTIVO con fecha_fin < hoy como VENCIDO */
    @Scheduled(cron = "0 10 9 * * *", zone = "America/Argentina/Buenos_Aires")
    public void marcarVencidos() {
        LocalDate hoy = LocalDate.now();
        List<AbonoMensual> aVencer = abonoRepository
                .findByEstadoAndFechaFinBefore(AbonoMensual.EstadoAbono.ACTIVO, hoy);
        aVencer.forEach(a -> a.setEstado(AbonoMensual.EstadoAbono.VENCIDO));
        abonoRepository.saveAll(aVencer);
        if (!aVencer.isEmpty()) {
            log.info("⏰ Abonos marcados como VENCIDO: {}", aVencer.size());
        }
    }
}
