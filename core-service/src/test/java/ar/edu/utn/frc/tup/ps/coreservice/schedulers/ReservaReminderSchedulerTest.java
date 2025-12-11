package ar.edu.utn.frc.tup.ps.coreservice.schedulers;

import ar.edu.utn.frc.tup.ps.coreservice.entities.Reserva;

import ar.edu.utn.frc.tup.ps.coreservice.repositories.ReservaRepository;
import ar.edu.utn.frc.tup.ps.coreservice.services.ReservaNotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;

class ReservaReminderSchedulerTest {

    @Mock private ReservaRepository reservaRepository;
    @Mock private ReservaNotificationService notifService;

    @InjectMocks private ReservaReminderScheduler scheduler;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void enviarRecordatoriosDiaAnterior_ok() {
        Reserva r = new Reserva();
        r.setId(1L);
        r.setFechaInicio(LocalDateTime.now().plusDays(1).withHour(10));
        r.setEstado(Reserva.EstadoReserva.ACTIVA);

        when(reservaRepository.findActivasEntre(any(), any())).thenReturn(List.of(r));

        scheduler.enviarRecordatoriosDiaAnterior();

        verify(notifService, times(1)).sendRecordatorioDiaAnterior(r);
    }

    @Test
    void enviarRecordatoriosProximos_ok() {
        Reserva r = new Reserva();
        r.setId(2L);
        r.setFechaInicio(LocalDateTime.now().plusMinutes(55));
        r.setEstado(Reserva.EstadoReserva.ACTIVA);

        when(reservaRepository.findActivasEntre(any(), any())).thenReturn(List.of(r));

        scheduler.enviarRecordatoriosProximos();

        verify(notifService, times(1)).sendRecordatorioProximo(r);
    }
}
