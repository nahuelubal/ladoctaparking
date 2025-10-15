package ar.edu.utn.frc.tup.ps.coreservice.controller;

import ar.edu.utn.frc.tup.ps.coreservice.entities.Tarifa;
import ar.edu.utn.frc.tup.ps.coreservice.services.TarifaService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class TarifaControllerTest {

    private MockMvc mockMvc;
    private TarifaService tarifaService; // Mock manual
    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        tarifaService = Mockito.mock(TarifaService.class); // creamos mock
        TarifaController controller = new TarifaController(tarifaService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build(); // inject mock
    }

    @Test
    void testGetAllTarifas() throws Exception {
        Tarifa t = new Tarifa();
        t.setId(1L);
        t.setMontoPorHora(BigDecimal.valueOf(100));
        t.setActivo(true);
        t.setFechaInicio(LocalDateTime.now());

        when(tarifaService.getAll()).thenReturn(List.of(t));

        mockMvc.perform(get("/api/tarifas")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }
}
