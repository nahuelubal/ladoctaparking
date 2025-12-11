package ar.edu.utn.frc.tup.ps.coreservice.controller;

import ar.edu.utn.frc.tup.ps.coreservice.dto.reportes.*;
import ar.edu.utn.frc.tup.ps.coreservice.services.ReporteService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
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

// 🔥 ESTA ES LA CORRECTA
import static org.hamcrest.Matchers.is;

@WebMvcTest(controllers = ReporteController.class)
@AutoConfigureMockMvc(addFilters = false)
class ReporteControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper mapper;

    @SuppressWarnings("removal")
    @MockBean
    ReporteService reporteService;

    @Test
    void testObtenerOcupacion_ok() throws Exception {
        OcupacionDTO dto = new OcupacionDTO(100, 40, 60, 40.0, List.of());
        Mockito.when(reporteService.getOcupacionActualYDiaria(any(), any()))
                .thenReturn(dto);

        mvc.perform(get("/api/reportes/ocupacion")
                        .param("from", "2025-01-01")
                        .param("to", "2025-01-10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ocupados", is(40)))
                .andExpect(jsonPath("$.porcentaje", is(40.0)));
    }

    @Test
    void testObtenerIngresos_ok() throws Exception {
        IngresoItemDTO item1 = new IngresoItemDTO("2025-01-01", new BigDecimal("1000.00"), 3L);
        IngresosResumenDTO dto = new IngresosResumenDTO(List.of(item1), new BigDecimal("1000.00"));

        Mockito.when(reporteService.getIngresos(any(), any()))
                .thenReturn(dto);

        mvc.perform(get("/api/reportes/ingresos")
                        .param("from", LocalDateTime.now().minusDays(5).toString())
                        .param("to", LocalDateTime.now().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grandTotal", is(1000.00)));
    }

    @Test
    void testAbonosVencidos_ok() throws Exception {

        AbonoItemDTO a1 = new AbonoItemDTO(
                1L,
                "Juan Pérez",
                "juan@example.com",
                LocalDate.now().minusDays(2),
                "VENCIDO"
        );

        AbonoEstadoDTO dto = new AbonoEstadoDTO(1L, List.of(a1));

        Mockito.when(reporteService.getAbonosPorEstado(anyString(), any(), any()))
                .thenReturn(dto);

        mvc.perform(get("/api/reportes/abonos")
                        .param("estado", "VENCIDO")
                        .param("from", "2025-01-01")
                        .param("to", "2025-01-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].nombre", is("Juan Pérez")))
                .andExpect(jsonPath("$.items[0].email", is("juan@example.com")))
                .andExpect(jsonPath("$.items[0].estado", is("VENCIDO")));
    }

    @Test
    void testOcupacionPorFranja_ok() throws Exception {

        FranjaHorariaDTO f = new FranjaHorariaDTO(
                LocalDateTime.now(),
                LocalDateTime.now().plusHours(1),
                10,
                50.0
        );

        Mockito.when(reporteService.getOcupacionPorFranja(any(), any(), anyString()))
                .thenReturn(List.of(f));

        mvc.perform(get("/api/reportes/ocupacion/franja")
                        .param("from", LocalDateTime.now().minusHours(2).toString())
                        .param("to", LocalDateTime.now().toString())
                        .param("bucket", "HOUR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].ocupacionMax", is(10)))
                .andExpect(jsonPath("$[0].ocupacionPromedio", is(50.0)));
    }
}
