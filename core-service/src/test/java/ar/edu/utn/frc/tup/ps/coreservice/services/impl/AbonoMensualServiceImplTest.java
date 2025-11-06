package ar.edu.utn.frc.tup.ps.coreservice.services.impl;

import ar.edu.utn.frc.tup.ps.coreservice.dto.AbonoMensualDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.CrearAbonoRequest;
import ar.edu.utn.frc.tup.ps.coreservice.entities.AbonoMensual;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Espacio;
import ar.edu.utn.frc.tup.ps.coreservice.entities.PagoAbono;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Tarifa;
import ar.edu.utn.frc.tup.ps.coreservice.entities.TipoVehiculo;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.AbonoMensualRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.EspacioRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.PagoAbonoRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.TarifaRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.TipoVehiculoRepository;
import ar.edu.utn.frc.tup.ps.coreservice.services.impl.AbonoMensualServiceImpl;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static ar.edu.utn.frc.tup.ps.coreservice.entities.AbonoMensual.EstadoAbono.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AbonoMensualServiceImplTest {

    @Mock AbonoMensualRepository abonoRepo;
    @Mock EspacioRepository espacioRepo;
    @Mock TipoVehiculoRepository tipoRepo;
    @Mock TarifaRepository tarifaRepo;
    @Mock PagoAbonoRepository pagoRepo;

    @InjectMocks AbonoMensualServiceImpl service;

    Espacio espacio;
    TipoVehiculo tipo;
    Tarifa tarifa;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        espacio = new Espacio();
        espacio.setId(10L);
        // Usa el enum real que tenés en el proyecto
        espacio.setEstado(Espacio.EstadoEspacio.LIBRE);

        tipo = new TipoVehiculo();
        tipo.setId(20L);

        tarifa = new Tarifa();
        tarifa.setId(30L);
        // ⚠️ IMPORTANTE: setear el montoMensual para evitar NPE en el service
        // (usa el nombre del getter que mostró el error)
        tarifa.setMontoMensual(BigDecimal.valueOf(10000));
    }

    @Test
    void crearAbono_ok_ocupaEspacio_y_registraPago() {
        // given
        when(espacioRepo.findById(10L)).thenReturn(Optional.of(espacio));
        when(tipoRepo.findById(20L)).thenReturn(Optional.of(tipo));
        when(tarifaRepo.findById(30L)).thenReturn(Optional.of(tarifa));

        ArgumentCaptor<AbonoMensual> abonoCap = ArgumentCaptor.forClass(AbonoMensual.class);
        when(abonoRepo.save(any())).thenAnswer(inv -> {
            AbonoMensual a = inv.getArgument(0);
            a.setId(99L);
            return a;
        });

        CrearAbonoRequest req = new CrearAbonoRequest();
        req.setUsuarioId(1L);
        req.setEspacioId(10L);
        req.setTipoVehiculoId(20L);
        req.setTarifaId(30L);
        req.setMetodoPago("MERCADO_PAGO");

        // when
        AbonoMensualDTO creado = service.crearAbono(req);

        // then
        assertNotNull(creado.getId());
        assertEquals(1L, creado.getUsuarioId());
        assertEquals(ACTIVO.toString(), creado.getEstado());
        assertEquals(LocalDate.now().plusMonths(1), creado.getFechaFin());

        verify(abonoRepo).save(abonoCap.capture());
        verify(pagoRepo, times(1)).save(any(PagoAbono.class));
        verify(espacioRepo, times(1)).save(argThat(e -> e.getEstado() == Espacio.EstadoEspacio.OCUPADO));
    }

    @Test
    void crearAbono_falla_si_noExisteEspacio() {
        when(espacioRepo.findById(10L)).thenReturn(Optional.empty());
        CrearAbonoRequest req = new CrearAbonoRequest();
        req.setEspacioId(10L); req.setTipoVehiculoId(20L); req.setTarifaId(30L); req.setUsuarioId(1L);

        assertThrows(EntityNotFoundException.class, () -> service.crearAbono(req));
    }

    @Test
    void cancelarAbono_cambiaEstado_y_liberaEspacio() {
        AbonoMensual abono = new AbonoMensual();
        abono.setId(5L);
        abono.setEstado(ACTIVO);
        abono.setEspacio(espacio);

        when(abonoRepo.findById(5L)).thenReturn(Optional.of(abono));

        AbonoMensualDTO cancelado = service.cancelarAbono(5L);

        assertEquals(CANCELADO.toString(), cancelado.getEstado());
        verify(espacioRepo).save(argThat(e -> e.getEstado() == Espacio.EstadoEspacio.LIBRE));
        verify(abonoRepo).save(abono);
    }

    @Test
    void renovarAbono_porDefecto30dias() {
        AbonoMensual abono = new AbonoMensual();
        abono.setId(5L);
        abono.setEstado(ACTIVO);
        abono.setFechaFin(LocalDate.now());

        when(abonoRepo.findById(5L)).thenReturn(Optional.of(abono));
        when(abonoRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        AbonoMensualDTO renovado = service.renovarAbono(5L);

        assertEquals(LocalDate.now().plusDays(30), renovado.getFechaFin());
        assertEquals(ACTIVO.toString(), renovado.getEstado());
    }

    @Test
    void listar_porUsuario() {
        Pageable pageable = PageRequest.of(0, 10);
        when(abonoRepo.findByUsuarioId(1L, pageable))
                .thenReturn(new PageImpl<>(List.of(new AbonoMensual(), new AbonoMensual())));

        var page = service.listar(1L, null, pageable);

        assertThat(page.getTotalElements()).isEqualTo(2);
        verify(abonoRepo).findByUsuarioId(1L, pageable);
    }

    @Test
    void marcarVencidos_actualizaEstados() {
        AbonoMensual a1 = new AbonoMensual(); a1.setEstado(ACTIVO); a1.setFechaFin(LocalDate.now().minusDays(1));
        AbonoMensual a2 = new AbonoMensual(); a2.setEstado(ACTIVO); a2.setFechaFin(LocalDate.now().minusDays(10));

        when(abonoRepo.findByEstadoAndFechaFinBefore(eq(ACTIVO), any(LocalDate.class)))
                .thenReturn(List.of(a1, a2));

        int afectados = service.marcarVencidos();

        assertEquals(2, afectados);
        assertEquals(VENCIDO, a1.getEstado());
        assertEquals(VENCIDO, a2.getEstado());
        verify(abonoRepo).saveAll(anyList());
    }
}
