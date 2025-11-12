package ar.edu.utn.frc.tup.ps.coreservice.controller;

import ar.edu.utn.frc.tup.ps.coreservice.dto.reportes.*;
import ar.edu.utn.frc.tup.ps.coreservice.services.ReporteService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ReporteController.class)
@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc(addFilters = false)
class ReporteControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @SuppressWarnings("removal")
    @MockBean private ReporteService reporteService;

    @Test
    void testGetOcupacion_returnsOk() throws Exception {
        OcupacionDTO dto = new OcupacionDTO(100, 60, 40, 60.0, List.of());
        Mockito.when(reporteService.getOcupacionActualYDiaria(any(), any())).thenReturn(dto);

        mockMvc.perform(get("/api/reportes/ocupacion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.capacidadTotal").value(100))
                .andExpect(jsonPath("$.ocupados").value(60));
    }

    @Test
    void testGetIngresos_returnsOk() throws Exception {
        IngresoItemDTO i1 = new IngresoItemDTO("2025-11-01", new BigDecimal("500.00"), 2L);
        IngresosResumenDTO dto = new IngresosResumenDTO(List.of(i1), new BigDecimal("500.00"));
        Mockito.when(reporteService.getIngresos(any(), any())).thenReturn(dto);

        mockMvc.perform(get("/api/reportes/ingresos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grandTotal").value(500.00));
    }

    @Test
    void testGetAbonos_returnsOk() throws Exception {
        AbonoItemDTO a = new AbonoItemDTO(1L, "Usuario 10", LocalDate.now(), "VENCIDO");
        AbonoEstadoDTO dto = new AbonoEstadoDTO(1L, List.of(a));
        Mockito.when(reporteService.getAbonosPorEstado(anyString(), any(), any())).thenReturn(dto);

        mockMvc.perform(get("/api/reportes/abonos?estado=VENCIDO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void testGetOcupacionFranja_returnsOk() throws Exception {
        FranjaHorariaDTO f = new FranjaHorariaDTO(LocalDateTime.now().minusHours(1), LocalDateTime.now(), 5, 50.0);
        Mockito.when(reporteService.getOcupacionPorFranja(any(), any(), any())).thenReturn(List.of(f));

        mockMvc.perform(get("/api/reportes/ocupacion/franja"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].ocupacionMax").value(5));
    }
}
