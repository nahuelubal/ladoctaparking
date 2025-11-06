package ar.edu.utn.frc.tup.ps.coreservice.controller;

import ar.edu.utn.frc.tup.ps.coreservice.config.MapperConfig;
import ar.edu.utn.frc.tup.ps.coreservice.dto.AbonoMensualDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.CrearAbonoRequest;
import ar.edu.utn.frc.tup.ps.coreservice.entities.AbonoMensual;
import ar.edu.utn.frc.tup.ps.coreservice.services.AbonoMensualService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static ar.edu.utn.frc.tup.ps.coreservice.entities.AbonoMensual.EstadoAbono.ACTIVO;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AbonoMensualController.class)
@AutoConfigureMockMvc(addFilters = false)
class AbonoMensualControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper mapper;

    @SuppressWarnings("removal")
    @MockitoBean
    AbonoMensualService service;

    @Test
    void listar_ok() throws Exception {
        AbonoMensualDTO a = new AbonoMensualDTO();
        a.setId(1L);
        a.setUsuarioId(9L);
        a.setEstado(ACTIVO.toString());

        Page<AbonoMensualDTO> page = new PageImpl<AbonoMensualDTO>(List.of(a));

        Mockito.when(service.listar(any(), any(), any(Pageable.class))).thenReturn(page);

        mvc.perform(get("/api/v1/abonos").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id", is(1)))
                .andExpect(jsonPath("$.content[0].estado", is("ACTIVO")));
    }

    @Test
    void obtener_ok() throws Exception {
        AbonoMensualDTO a = new AbonoMensualDTO();
        a.setId(2L);
        a.setUsuarioId(5L);
        a.setEstado(ACTIVO.toString());

        Mockito.when(service.obtener(2L)).thenReturn(a);

        mvc.perform(get("/api/v1/abonos/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuarioId", is(5)))
                .andExpect(jsonPath("$.estado", is("ACTIVO")));
    }

    @Test
    void crear_ok() throws Exception {
        var req = new CrearAbonoRequest();
        req.setUsuarioId(1L);
        req.setEspacioId(10L);
        req.setTipoVehiculoId(20L);
        req.setTarifaId(30L);
        req.setMetodoPago("MERCADO_PAGO");

        AbonoMensualDTO creado = new AbonoMensualDTO();
        creado.setId(77L);
        creado.setUsuarioId(1L);
        creado.setEstado(ACTIVO.toString());
        creado.setFechaInicio(LocalDate.now());
        creado.setFechaFin(LocalDate.now().plusMonths(1));

        Mockito.when(service.crearAbono(any())).thenReturn(creado);

        mvc.perform(post("/api/v1/abonos/crear")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(77)))
                .andExpect(jsonPath("$.estado", is("ACTIVO")));
    }

    @Test
    void cancelar_ok() throws Exception {
        AbonoMensualDTO cancelado = new AbonoMensualDTO();
        cancelado.setId(5L);
        cancelado.setEstado(AbonoMensual.EstadoAbono.CANCELADO.toString());

        Mockito.when(service.cancelarAbono(5L)).thenReturn(cancelado);

        mvc.perform(put("/api/v1/abonos/cancelar/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado", is("CANCELADO")));
    }

    @Test
    void renovar_ok() throws Exception {
        AbonoMensualDTO renovado = new AbonoMensualDTO();
        renovado.setId(6L);
        renovado.setEstado(ACTIVO.toString());
        renovado.setFechaFin(LocalDate.now().plusDays(30));

        Mockito.when(service.renovarAbono(6L)).thenReturn(renovado);

        mvc.perform(put("/api/v1/abonos/renovar/6").param("dias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado", is("ACTIVO")));
    }
}
