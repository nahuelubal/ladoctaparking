package ar.edu.utn.frc.tup.ps.coreservice.controller;


import ar.edu.utn.frc.tup.ps.coreservice.dtos.TicketCreateDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dtos.TicketEntradaDto;
import ar.edu.utn.frc.tup.ps.coreservice.services.TicketService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.ArgumentMatchers.any;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TicketControllerTest {

    private MockMvc mockMvc;

    @Mock
    private TicketService ticketService;

    private TicketController ticketController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        ticketController = new TicketController(ticketService);
        mockMvc = MockMvcBuilders.standaloneSetup(ticketController).build();
    }

    // ---------------- EXISTENTES ----------------
    @Test
    void registrarEntrada_retornaTicketDTO() throws Exception {
        TicketCreateDTO dto = new TicketCreateDTO();
        dto.setPatente("ABC123");
        dto.setTipoVehiculoId(1L);

        TicketEntradaDto ticketDTO = new TicketEntradaDto();
        ticketDTO.setPatente("ABC123");

        when(ticketService.registrarEntrada(any(TicketCreateDTO.class))).thenReturn(ticketDTO);

        mockMvc.perform(post("/api/tickets/entrada")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.patente").value("ABC123"));
    }

    @Test
    void registrarSalida_retornaTicketDTO() throws Exception {
        TicketEntradaDto ticketDTO = new TicketEntradaDto();
        ticketDTO.setPatente("XYZ999");

        when(ticketService.registrarSalida(1L)).thenReturn(ticketDTO);

        mockMvc.perform(post("/api/tickets/salida/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.patente").value("XYZ999"));
    }

    @Test
    void listarActivos_retornaLista() throws Exception {
        TicketEntradaDto t1 = new TicketEntradaDto();
        t1.setPatente("AAA111");
        TicketEntradaDto t2 = new TicketEntradaDto();
        t2.setPatente("BBB222");

        when(ticketService.listarTicketsActivos()).thenReturn(List.of(t1, t2));

        mockMvc.perform(get("/api/tickets/activos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].patente").value("AAA111"))
                .andExpect(jsonPath("$[1].patente").value("BBB222"));
    }

    @Test
    void buscarPorCodigo_ticketEncontrado() throws Exception {
        TicketEntradaDto ticketDTO = new TicketEntradaDto();
        ticketDTO.setCodigoUnico("ABC123");

        when(ticketService.buscarPorCodigo("ABC123")).thenReturn(Optional.of(ticketDTO));

        mockMvc.perform(get("/api/tickets/ABC123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigoUnico").value("ABC123"));
    }

    @Test
    void buscarPorCodigo_ticketNoEncontrado() throws Exception {
        when(ticketService.buscarPorCodigo("XYZ999")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/tickets/XYZ999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void historial_retornaTodosLosTickets() throws Exception {
        TicketEntradaDto t1 = new TicketEntradaDto();
        t1.setPatente("AAA111");
        TicketEntradaDto t2 = new TicketEntradaDto();
        t2.setPatente("BBB222");

        when(ticketService.historialTickets()).thenReturn(List.of(t1, t2));

        mockMvc.perform(get("/api/tickets/historial"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].patente").value("AAA111"))
                .andExpect(jsonPath("$[1].patente").value("BBB222"));
    }

    @Test
    void getAllTiposVehiculos_retornaLista() throws Exception {
        ar.edu.utn.frc.tup.ps.coreservice.dtos.TipoVehiculoDTO tipo1 = new ar.edu.utn.frc.tup.ps.coreservice.dtos.TipoVehiculoDTO();
        tipo1.setId(1L);
        tipo1.setNombre("Auto");

        ar.edu.utn.frc.tup.ps.coreservice.dtos.TipoVehiculoDTO tipo2 = new ar.edu.utn.frc.tup.ps.coreservice.dtos.TipoVehiculoDTO();
        tipo2.setId(2L);
        tipo2.setNombre("Moto");

        when(ticketService.obtenerTiposVehiculos()).thenReturn(List.of(tipo1, tipo2));

        mockMvc.perform(get("/api/tickets/tipos-vehiculos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nombre").value("Auto"))
                .andExpect(jsonPath("$[1].nombre").value("Moto"));
    }

    // ---------------- NUEVOS ----------------

    @Test
    void buscarPorPatente_retornaTicketSiExiste() throws Exception {
        TicketEntradaDto ticket = new TicketEntradaDto();
        ticket.setPatente("PAT123");

        when(ticketService.buscarPorPatente("PAT123")).thenReturn(Optional.of(ticket));

        mockMvc.perform(get("/api/tickets/patente/PAT123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.patente").value("PAT123"));
    }

    @Test
    void buscarPorPatente_retornaNotFoundSiNoExiste() throws Exception {
        when(ticketService.buscarPorPatente("NOPAT")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/tickets/patente/NOPAT"))
                .andExpect(status().isNotFound());
    }

    @Test
    void buscarPorId_retornaTicketSiExiste() throws Exception {
        TicketEntradaDto ticket = new TicketEntradaDto();
        ticket.setId(10L);

        when(ticketService.buscarPorId(10L)).thenReturn(Optional.of(ticket));

        mockMvc.perform(get("/api/tickets/id/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    void buscarPorId_retornaNotFoundSiNoExiste() throws Exception {
        when(ticketService.buscarPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/tickets/id/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void filtrarTodos_retornaLista() throws Exception {
        TicketEntradaDto t1 = new TicketEntradaDto();
        t1.setPatente("AAA111");
        TicketEntradaDto t2 = new TicketEntradaDto();
        t2.setPatente("BBB222");

        when(ticketService.filtrarTodos()).thenReturn(List.of(t1, t2));

        mockMvc.perform(get("/api/tickets/filtrar/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void filtrarActivos_retornaLista() throws Exception {
        TicketEntradaDto t1 = new TicketEntradaDto();
        t1.setEstado("ACTIVO");

        when(ticketService.filtrarActivos()).thenReturn(List.of(t1));

        mockMvc.perform(get("/api/tickets/filtrar/activos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].estado").value("ACTIVO"));
    }

    @Test
    void filtrarPagados_retornaLista() throws Exception {
        TicketEntradaDto t1 = new TicketEntradaDto();
        t1.setEstado("PAGADO");

        when(ticketService.filtrarPagados()).thenReturn(List.of(t1));

        mockMvc.perform(get("/api/tickets/filtrar/pagados"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].estado").value("PAGADO"));
    }

    @Test
    void filtrarCancelados_retornaLista() throws Exception {
        TicketEntradaDto t1 = new TicketEntradaDto();
        t1.setEstado("CANCELADO");

        when(ticketService.filtrarCancelados()).thenReturn(List.of(t1));

        mockMvc.perform(get("/api/tickets/filtrar/cancelados"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].estado").value("CANCELADO"));
    }
}
