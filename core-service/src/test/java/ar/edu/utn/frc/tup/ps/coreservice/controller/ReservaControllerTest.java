package ar.edu.utn.frc.tup.ps.coreservice.controller;

import ar.edu.utn.frc.tup.ps.coreservice.config.MapperConfig;
import ar.edu.utn.frc.tup.ps.coreservice.dto.CrearReservaRequest;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Reserva;
import ar.edu.utn.frc.tup.ps.coreservice.services.ReservaService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ReservaController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(MapperConfig.class)
class ReservaControllerTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper mapper;
    @SuppressWarnings("removal")
    @MockBean
    ReservaService reservaService;

    @Test
    void crear_ok() throws Exception {
        CrearReservaRequest req = new CrearReservaRequest();
        req.setUsuarioId(1L);
        req.setEspacioId(10L);
        req.setTipoVehiculoId(2L);
        req.setFechaInicio(LocalDateTime.now().plusDays(1));
        req.setFechaFin(LocalDateTime.now().plusDays(1).plusHours(2));

        Reserva r = new Reserva();
        r.setId(1L);
        r.setUsuarioId(1L);
        r.setEstado(Reserva.EstadoReserva.ACTIVA);
        r.setFechaInicio(req.getFechaInicio());
        r.setFechaFin(req.getFechaFin());

        Mockito.when(reservaService.crearReserva(any())).thenReturn(r);

        mvc.perform(post("/api/v1/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.estado", is("ACTIVA")));
    }

    @Test
    void obtener_ok() throws Exception {
        Reserva r = new Reserva();
        r.setId(99L);
        r.setUsuarioId(5L);
        r.setEstado(Reserva.EstadoReserva.ACTIVA);

        Mockito.when(reservaService.obtenerReserva(99L)).thenReturn(r);

        mvc.perform(get("/api/v1/reservas/99"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuarioId", is(5)))
                .andExpect(jsonPath("$.estado", is("ACTIVA")));
    }

    @Test
    void listar_ok() throws Exception {
        Reserva r = new Reserva();
        r.setId(1L);
        r.setUsuarioId(7L);
        r.setEstado(Reserva.EstadoReserva.ACTIVA);

        Mockito.when(reservaService.listarReservas(any())).thenReturn(List.of(r));

        mvc.perform(get("/api/v1/reservas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[0].estado", is("ACTIVA")));
    }

    @Test
    void cancelar_ok() throws Exception {
        Reserva r = new Reserva();
        r.setId(3L);
        r.setEstado(Reserva.EstadoReserva.CANCELADA);

        Mockito.when(reservaService.cancelarReserva(3L)).thenReturn(r);

        mvc.perform(put("/api/v1/reservas/3/cancelar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado", is("CANCELADA")));
    }
}
