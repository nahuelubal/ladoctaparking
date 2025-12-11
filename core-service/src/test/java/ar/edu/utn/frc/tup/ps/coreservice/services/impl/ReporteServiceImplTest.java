package ar.edu.utn.frc.tup.ps.coreservice.services.impl;

import ar.edu.utn.frc.tup.ps.coreservice.dto.IngresosAnualesResponse;
import ar.edu.utn.frc.tup.ps.coreservice.dto.IngresosMensualesResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import ar.edu.utn.frc.tup.ps.coreservice.dto.reportes.*;
import ar.edu.utn.frc.tup.ps.coreservice.entities.*;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class ReporteServiceImplTest {

    @Mock private TicketRepository ticketRepository;
    @Mock private PagoRepository pagoRepository;
    @Mock private AbonoMensualRepository abonoMensualRepository;
    @Mock private EspacioRepository espacioRepository;

    @InjectMocks private ReporteServiceImpl reporteService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // ==================== OCUPACIÓN ====================
    @Test
    void testGetOcupacionActualYDiaria_ok() {
        when(espacioRepository.count()).thenReturn(10L);
        when(ticketRepository.countActivosEn(any())).thenReturn(4L);

        OcupacionDTO dto = reporteService.getOcupacionActualYDiaria(LocalDate.now().minusDays(2), LocalDate.now());

        assertThat(dto.getCapacidadTotal()).isEqualTo(10);
        assertThat(dto.getOcupados()).isEqualTo(4);
        assertThat(dto.getPorcentaje()).isEqualTo(40.0);
        assertThat(dto.getOcupacionDiaria()).isNotEmpty();
    }

    // ==================== INGRESOS ====================
    @Test
    void testGetIngresos_ok() {
        Object[] row1 = {LocalDate.of(2025, 11, 1), new BigDecimal("1000.00"), 3L};
        Object[] row2 = {LocalDate.of(2025, 11, 2), new BigDecimal("500.00"), 2L};
        when(pagoRepository.findIngresosAgrupadosPorDia(any(), any()))
                .thenReturn(List.of(row1, row2));

        IngresosResumenDTO dto = reporteService.getIngresos(LocalDateTime.now().minusDays(5), LocalDateTime.now());

        assertThat(dto.getItems()).hasSize(2);
        assertThat(dto.getGrandTotal()).isEqualByComparingTo(new BigDecimal("1500.00"));
    }

    // ==================== ABONOS ====================
    @Test
    void testGetAbonosPorEstado_ok() {
        AbonoMensual a1 = new AbonoMensual();
        a1.setId(1L);
        a1.setUsuarioId(10L);
        a1.setFechaFin(LocalDate.now().minusDays(1));
        a1.setEstado(AbonoMensual.EstadoAbono.VENCIDO);

        when(abonoMensualRepository.findByEstadoAndFechaFinBetween(any(), any(), any()))
                .thenReturn(List.of(a1));

        AbonoEstadoDTO dto = reporteService.getAbonosPorEstado("VENCIDO", LocalDate.now().minusDays(7), LocalDate.now());
        assertThat(dto.getItems()).hasSize(1);
        assertThat(dto.getItems().get(0).getEstado()).isEqualTo("VENCIDO");
    }

    // ==================== OCUPACIÓN POR FRANJA ====================
    @Test
    void testGetOcupacionPorFranja_ok() {
        Ticket t = new Ticket();
        t.setHoraEntrada(LocalDateTime.now().minusHours(1));
        t.setHoraSalida(LocalDateTime.now().plusHours(1));
        t.setEstado(EstadoTicket.ACTIVO);

        when(espacioRepository.count()).thenReturn(10L);
        when(ticketRepository.findBetweenDates(any(), any())).thenReturn(List.of(t));

        List<FranjaHorariaDTO> franjas = reporteService.getOcupacionPorFranja(
                LocalDateTime.now().minusHours(2),
                LocalDateTime.now(),
                "HOUR"
        );

        assertThat(franjas).isNotEmpty();
        assertThat(franjas.get(0).getOcupacionMax()).isGreaterThanOrEqualTo(1);
    }
    @Test
    void testGetIngresosMensuales_ok() {
        Object[] row1 = {2025, 1, new BigDecimal("1200.00")};
        Object[] row2 = {2025, 2, new BigDecimal("800.00")};

        when(pagoRepository.findIngresosAgrupadosPorMes(any(), any()))
                .thenReturn(List.of(row1, row2));

        IngresosMensualesResponse dto = reporteService.getIngresosMensuales(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 12, 31)
        );

        assertThat(dto.getItems()).hasSize(2);

        assertThat(dto.getItems().get(0).getAnio()).isEqualTo(2025);
        assertThat(dto.getItems().get(0).getMes()).isEqualTo(1);
        assertThat(dto.getItems().get(0).getTotal()).isEqualByComparingTo("1200.00");

        assertThat(dto.getTotalGeneral()).isEqualByComparingTo("2000.00");
    }
    @Test
    void testGetIngresosAnuales_ok() {
        Object[] row1 = {2024, new BigDecimal("5000.00")};
        Object[] row2 = {2025, new BigDecimal("7000.00")};

        when(pagoRepository.findIngresosAgrupadosPorAnio(any(), any()))
                .thenReturn(List.of(row1, row2));

        IngresosAnualesResponse dto = reporteService.getIngresosAnuales(
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2025, 12, 31)
        );

        assertThat(dto.getItems()).hasSize(2);

        assertThat(dto.getItems().get(0).getAnio()).isEqualTo(2024);
        assertThat(dto.getItems().get(0).getTotal()).isEqualByComparingTo("5000.00");

        assertThat(dto.getTotalGeneral()).isEqualByComparingTo("12000.00");
    }
    @Test
    void testGetIngresosAnuales_empty() {
        when(pagoRepository.findIngresosAgrupadosPorAnio(any(), any()))
                .thenReturn(List.of());

        IngresosAnualesResponse dto = reporteService.getIngresosAnuales(
                LocalDate.now().minusYears(2),
                LocalDate.now()
        );

        assertThat(dto.getItems()).isEmpty();
        assertThat(dto.getTotalGeneral()).isEqualByComparingTo("0.00");
    }



}
