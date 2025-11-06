package ar.edu.utn.frc.tup.ps.coreservice.services.impl;

import ar.edu.utn.frc.tup.ps.coreservice.dto.CrearReservaRequest;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Espacio;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Reserva;
import ar.edu.utn.frc.tup.ps.coreservice.entities.TipoVehiculo;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.EspacioRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.ReservaRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.TipoVehiculoRepository;
import ar.edu.utn.frc.tup.ps.coreservice.services.ReservaNotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReservaServiceImplTest {

    @Mock private ReservaRepository reservaRepository;
    @Mock private EspacioRepository espacioRepository;
    @Mock private TipoVehiculoRepository tipoVehiculoRepository;
    @Mock private ReservaNotificationService reservaNotificationService;

    @InjectMocks private ReservaServiceImpl reservaService;

    private CrearReservaRequest req;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        req = new CrearReservaRequest();
        req.setUsuarioId(1L);
        req.setEspacioId(2L);
        req.setTipoVehiculoId(3L);
        req.setFechaInicio(LocalDateTime.now().plusHours(2));
        req.setFechaFin(LocalDateTime.now().plusHours(4));
    }

    @Test
    void crearReserva_ok() {
        Espacio esp = new Espacio(); esp.setId(2L);
        TipoVehiculo tipo = new TipoVehiculo(); tipo.setId(3L);

        when(espacioRepository.findById(2L)).thenReturn(Optional.of(esp));
        when(tipoVehiculoRepository.findById(3L)).thenReturn(Optional.of(tipo));
        when(reservaRepository.findReservasSuperpuestas(any(), any(), any())).thenReturn(List.of());
        when(reservaRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Reserva r = reservaService.crearReserva(req);

        assertThat(r.getEstado()).isEqualTo(Reserva.EstadoReserva.ACTIVA);
        verify(reservaNotificationService).sendConfirmacion(any());
    }

    @Test
    void crearReserva_espacioNoDisponible_lanzaExcepcion() {
        when(espacioRepository.findById(anyLong())).thenReturn(Optional.of(new Espacio()));
        when(tipoVehiculoRepository.findById(anyLong())).thenReturn(Optional.of(new TipoVehiculo()));
        when(reservaRepository.findReservasSuperpuestas(any(), any(), any())).thenReturn(List.of(new Reserva()));

        assertThatThrownBy(() -> reservaService.crearReserva(req))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("ya está reservado");
    }

    @Test
    void cancelarReserva_ok() {
        Reserva r = new Reserva();
        r.setId(1L);
        r.setEstado(Reserva.EstadoReserva.ACTIVA);

        when(reservaRepository.findById(1L)).thenReturn(Optional.of(r));
        when(reservaRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Reserva cancelada = reservaService.cancelarReserva(1L);

        assertThat(cancelada.getEstado()).isEqualTo(Reserva.EstadoReserva.CANCELADA);
        verify(reservaNotificationService).sendCancelacion(any());
    }
    @Test
    void crearReserva_tipoVehiculoNoEncontrado_lanzaExcepcion() {
        when(espacioRepository.findById(anyLong())).thenReturn(Optional.of(new Espacio()));
        when(tipoVehiculoRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservaService.crearReserva(req))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Tipo de vehículo no encontrado");
    }
    @Test
    void crearReserva_espacioNoEncontrado_lanzaExcepcion() {
        when(espacioRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservaService.crearReserva(req))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Espacio no encontrado");
    }


}
