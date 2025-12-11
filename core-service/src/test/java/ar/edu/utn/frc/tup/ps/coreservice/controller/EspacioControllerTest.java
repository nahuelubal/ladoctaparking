package ar.edu.utn.frc.tup.ps.coreservice.controller;

import ar.edu.utn.frc.tup.ps.coreservice.dto.EspacioDTO;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Espacio;
import ar.edu.utn.frc.tup.ps.coreservice.services.EspacioService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(EspacioController.class)
@AutoConfigureMockMvc(addFilters = false)
class EspacioControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EspacioService espacioService;
    @Test
    void getSpacesByEstado_ShouldReturnFilteredList() throws Exception {
        EspacioDTO dto = new EspacioDTO(1L, "A1", "LIBRE", 1L);
        when(espacioService.getSpacesByEstado(Espacio.EstadoEspacio.LIBRE))
                .thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/espacios")
                        .param("estado", "LIBRE")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value("A1"))
                .andExpect(jsonPath("$[0].estado").value("LIBRE"))
                .andExpect(jsonPath("$[0].tipoVehiculoId").value(1L));
    }

    @Test
    void getSpacesForMap_ShouldReturnGroupedLists() throws Exception {
        EspacioDTO libre = new EspacioDTO(1L, "A1", "LIBRE", 1L);
        EspacioDTO ocupado = new EspacioDTO(2L, "A2", "OCUPADO", 1L);

        Map<String, List<EspacioDTO>> grouped = Map.of(
                "allSpaces", List.of(libre, ocupado),
                "freeSpaces", List.of(libre),
                "occupiedSpaces", List.of(ocupado),
                "reservedSpaces", List.of()
        );

        when(espacioService.getSpacesForMap()).thenReturn(grouped);

        mockMvc.perform(get("/api/v1/espacios/map")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.allSpaces[0].codigo").value("A1"))
                .andExpect(jsonPath("$.occupiedSpaces[0].codigo").value("A2"));
    }
}
