package ar.edu.utn.frc.tup.ps.coreservice.services.impl;

import ar.edu.utn.frc.tup.ps.coreservice.dto.CrearReservaRequest;
import ar.edu.utn.frc.tup.ps.coreservice.dto.ReservaDTO;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Espacio;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Reserva;
import ar.edu.utn.frc.tup.ps.coreservice.entities.TipoVehiculo;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.EspacioRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.ReservaRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.TarifaRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.TipoVehiculoRepository;
import ar.edu.utn.frc.tup.ps.coreservice.services.ReservaNotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class ReservaServiceImplTest {

    @Mock private ReservaRepository reservaRepository;
    @Mock private EspacioRepository espacioRepository;
    @Mock private TipoVehiculoRepository tipoVehiculoRepository;
    @Mock private ReservaNotificationService reservaNotificationService;
    @Mock private TarifaRepository tarifaRepository;

    @InjectMocks
    private ReservaServiceImpl reservaService;

    private CrearReservaRequest req;

    @BeforeEach
    void setUp() {
        req = new CrearReservaRequest();
        req.setUsuarioId(1L);
        req.setEspacioId(2L);
        req.setTipoVehiculoId(3L);
        req.setPatente("abc123");
        req.setFechaInicio(LocalDateTime.now().plusHours(2));
        req.setFechaFin(LocalDateTime.now().plusHours(4));
    }

    // ======================================================
    // =                CREAR RESERVA OK                   =
    // ======================================================

    @Test
    void crearReserva_ok() {

        Espacio esp = new Espacio();
        esp.setId(2L);
        esp.setEstado(Espacio.EstadoEspacio.LIBRE);

        TipoVehiculo tipo = new TipoVehiculo();
        tipo.setId(3L);

        when(espacioRepository.findById(2L)).thenReturn(Optional.of(esp));
        when(tipoVehiculoRepository.findById(3L)).thenReturn(Optional.of(tipo));

        when(reservaRepository.findReservasSuperpuestas(any(), any(), any()))
                .thenReturn(List.of());

        when(reservaRepository.saveAndFlush(any()))
                .thenAnswer(i -> i.getArgument(0));

        Reserva r = reservaService.crearReserva(req);

        assertThat(r.getEstado()).isEqualTo(Reserva.EstadoReserva.ACTIVA);
        assertThat(r.getEspacio().getId()).isEqualTo(2);
        assertThat(r.getTipoVehiculo().getId()).isEqualTo(3);

        verify(reservaNotificationService).sendConfirmacion(any());
    }

    // ======================================================
    // =     CREAR RESERVA SOLAPADA → EXCEPCIÓN            =
    // ======================================================

    @Test
    void crearReserva_espacioNoDisponible_lanzaExcepcion() {

        when(espacioRepository.findById(anyLong())).thenReturn(Optional.of(new Espacio()));
        when(tipoVehiculoRepository.findById(anyLong())).thenReturn(Optional.of(new TipoVehiculo()));

        when(reservaRepository.findReservasSuperpuestas(any(), any(), any()))
                .thenReturn(List.of(new Reserva()));

        assertThatThrownBy(() -> reservaService.crearReserva(req))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("ya está reservado");
    }

    // ======================================================
    // =   CREAR RESERVA TIPO VEHÍCULO NO ENCONTRADO       =
    // ======================================================

    @Test
    void crearReserva_tipoVehiculoNoEncontrado_lanzaExcepcion() {

        when(espacioRepository.findById(anyLong())).thenReturn(Optional.of(new Espacio()));
        when(tipoVehiculoRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservaService.crearReserva(req))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Tipo de vehículo no encontrado");
    }

    // ======================================================
    // =        CREAR RESERVA ESPACIO NO ENCONTRADO        =
    // ======================================================

    @Test
    void crearReserva_espacioNoEncontrado_lanzaExcepcion() {

        when(espacioRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservaService.crearReserva(req))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Espacio no encontrado");
    }

    // ======================================================
    // =                CANCELAR RESERVA OK                =
    // ======================================================

    @Test
    void cancelarReserva_ok() {

        Reserva r = new Reserva();
        r.setId(1L);
        r.setEstado(Reserva.EstadoReserva.ACTIVA);

        when(reservaRepository.findById(1L)).thenReturn(Optional.of(r));
        when(reservaRepository.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));

        Reserva cancelada = reservaService.cancelarReserva(1L);

        assertThat(cancelada.getEstado()).isEqualTo(Reserva.EstadoReserva.CANCELADA);
        verify(reservaNotificationService).sendCancelacion(any());
    }

    // ======================================================
    // =               MODIFICAR RESERVA OK                =
    // ======================================================

    @Test
    void modificarReserva_ok() {

        Reserva existente = new Reserva();
        existente.setId(10L);
        existente.setUsuarioId(1L);
        existente.setPatente("AAA111");

        Espacio esp = new Espacio();
        esp.setId(2L);

        TipoVehiculo tipo = new TipoVehiculo();
        tipo.setId(3L);

        when(reservaRepository.findById(10L)).thenReturn(Optional.of(existente));

        when(reservaRepository.existeReservaSuperpuestaModificar(anyLong(), any(), any(), anyLong()))
                .thenReturn(false);

        when(espacioRepository.findById(2L)).thenReturn(Optional.of(esp));
        when(tipoVehiculoRepository.findById(3L)).thenReturn(Optional.of(tipo));

        when(reservaRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        ReservaDTO dto = reservaService.modificarReserva(10L, req);

        assertThat(dto.getEspacioId()).isEqualTo(2L);
        assertThat(dto.getTipoVehiculoId()).isEqualTo(3L);
        assertThat(dto.getUsuarioId()).isEqualTo(1L);
    }

    // ======================================================
    // =         MODIFICAR RESERVA SOLAPADA EX              =
    // ======================================================

    @Test
    void modificarReserva_solapada_lanzaExcepcion() {

        Reserva existente = new Reserva();
        existente.setId(10L);

        when(reservaRepository.findById(10L)).thenReturn(Optional.of(existente));

        when(reservaRepository.existeReservaSuperpuestaModificar(anyLong(), any(), any(), anyLong()))
                .thenReturn(true);

        assertThatThrownBy(() -> reservaService.modificarReserva(10L, req))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("superpone");
    }

    // ======================================================
    // =        MODIFICAR RESERVA FECHA PASADA EX          =
    // ======================================================

    @Test
    void modificarReserva_fechaInicioPasada_lanzaExcepcion() {

        Reserva existente = new Reserva();
        existente.setId(10L);

        when(reservaRepository.findById(10L)).thenReturn(Optional.of(existente));

        CrearReservaRequest badReq = new CrearReservaRequest();
        badReq.setUsuarioId(1L);
        badReq.setEspacioId(2L);
        badReq.setTipoVehiculoId(3L);
        badReq.setFechaInicio(LocalDateTime.now().minusHours(1));
        badReq.setFechaFin(LocalDateTime.now().plusHours(1));

        assertThatThrownBy(() -> reservaService.modificarReserva(10L, badReq))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("pasado");
    }

    // ======================================================
    // =        MODIFICAR RESERVA NO ENCONTRADA            =
    // ======================================================

    @Test
    void modificarReserva_reservaNoEncontrada_lanzaExcepcion() {

        when(reservaRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservaService.modificarReserva(999L, req))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("no encontrada");
    }
}
