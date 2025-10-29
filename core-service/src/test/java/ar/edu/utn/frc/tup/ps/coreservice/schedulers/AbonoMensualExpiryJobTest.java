package ar.edu.utn.frc.tup.ps.coreservice.schedulers;
import ar.edu.utn.frc.tup.ps.coreservice.entities.AbonoMensual;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.AbonoMensualRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static ar.edu.utn.frc.tup.ps.coreservice.entities.AbonoMensual.EstadoAbono.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AbonoMensualExpiryJobTest {

    @Test
    void marcaVencidos_activosAntesDeHoy() {
        AbonoMensualRepository repo = mock(AbonoMensualRepository.class);
        AbonoMensualExpiryJob job = new AbonoMensualExpiryJob(repo);

        AbonoMensual a1 = new AbonoMensual(); a1.setEstado(ACTIVO); a1.setFechaFin(LocalDate.now().minusDays(1));
        AbonoMensual a2 = new AbonoMensual(); a2.setEstado(ACTIVO); a2.setFechaFin(LocalDate.now().minusDays(10));

        when(repo.findByEstadoAndFechaFinBefore(eq(ACTIVO), any(LocalDate.class)))
                .thenReturn(List.of(a1, a2));

        job.marcarVencidos();

        assert a1.getEstado() == VENCIDO;
        assert a2.getEstado() == VENCIDO;
        verify(repo).saveAll(anyList());
    }
}
