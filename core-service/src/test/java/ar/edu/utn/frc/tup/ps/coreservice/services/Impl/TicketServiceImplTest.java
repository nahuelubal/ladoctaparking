package ar.edu.utn.frc.tup.ps.coreservice.services.Impl;

import ar.edu.utn.frc.tup.ps.coreservice.Dtos.TicketCreateDTO;
import ar.edu.utn.frc.tup.ps.coreservice.Dtos.TicketEntradaDto;
import ar.edu.utn.frc.tup.ps.coreservice.entities.*;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TicketServiceImplTest {

    private TicketRepository ticketRepository;
    private TarifaRepository tarifaRepository;
    private EspacioRepository espacioRepository;
    private VehiculoRepository vehiculoRepository;
    private ModelMapper modelMapper;
    private TipoVehiculoRepository tipoVehiculoRepository;

    private TicketServiceImpl ticketService;

    @BeforeEach
    void setUp() {
        ticketRepository = mock(TicketRepository.class);
        tarifaRepository = mock(TarifaRepository.class);
        espacioRepository = mock(EspacioRepository.class);
        vehiculoRepository = mock(VehiculoRepository.class);
        tipoVehiculoRepository = mock(TipoVehiculoRepository.class);
        modelMapper = new ModelMapper();

        ticketService = new TicketServiceImpl(ticketRepository, tarifaRepository, espacioRepository, vehiculoRepository, modelMapper,tipoVehiculoRepository);
    }

    @Test
    void registrarEntrada_espacioLibre_guardarTicket() {
        Espacio espacio = new Espacio();
        espacio.setId(1L);
        espacio.setEstado(Espacio.EstadoEspacio.LIBRE);

        TicketCreateDTO dto = new TicketCreateDTO();
        dto.setEspacioId(1L);
        dto.setPatente("ABC123");
        dto.setTipoVehiculoId(1L);

        when(espacioRepository.findById(1L)).thenReturn(Optional.of(espacio));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(i -> i.getArgument(0));

        TicketEntradaDto result = ticketService.registrarEntrada(dto);

        assertNotNull(result.getCodigoUnico());
        assertEquals("ABC123", result.getPatente());
        verify(espacioRepository).save(espacio);
        assertEquals(Espacio.EstadoEspacio.OCUPADO, espacio.getEstado());
        verify(ticketRepository).save(any(Ticket.class));
    }

    @Test
    void registrarEntrada_espacioOcupado_lanzaExcepcion() {
        Espacio espacio = new Espacio();
        espacio.setId(1L);
        espacio.setEstado(Espacio.EstadoEspacio.OCUPADO);

        when(espacioRepository.findById(1L)).thenReturn(Optional.of(espacio));

        TicketCreateDTO dto = new TicketCreateDTO();
        dto.setEspacioId(1L);
        dto.setPatente("XYZ999");
        dto.setTipoVehiculoId(1L);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> ticketService.registrarEntrada(dto));

        assertEquals("El espacio no está libre", ex.getMessage());
        verify(ticketRepository, never()).save(any());
    }

    @Test
    void registrarSalida_calculaMonto_totalYLiberaEspacio() {
        Espacio espacio = new Espacio();
        espacio.setEstado(Espacio.EstadoEspacio.OCUPADO);

        Tarifa tarifa = new Tarifa();
        tarifa.setMontoPorHora(new BigDecimal("10"));

        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setHoraEntrada(LocalDateTime.now().minusHours(2));
        ticket.setEspacio(espacio);
        ticket.setEstado(EstadoTicket.ACTIVO);
        ticket.setTarifaUsada(tarifa);

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(i -> i.getArgument(0));

        TicketEntradaDto result = ticketService.registrarSalida(1L);

        assertEquals(EstadoTicket.PAGADO, ticket.getEstado());
        assertEquals(Espacio.EstadoEspacio.LIBRE, espacio.getEstado());
        assertNotNull(ticket.getHoraSalida());
        assertEquals(new BigDecimal("20"), ticket.getMontoTotal()); // 2 horas * 10
    }

    @Test
    void listarTicketsActivos_retornaDTOs() {
        Ticket t1 = new Ticket();
        t1.setId(1L);
        t1.setEstado(EstadoTicket.ACTIVO);

        Ticket t2 = new Ticket();
        t2.setId(2L);
        t2.setEstado(EstadoTicket.ACTIVO);

        when(ticketRepository.findByEstado(EstadoTicket.ACTIVO)).thenReturn(List.of(t1, t2));

        List<TicketEntradaDto> result = ticketService.listarTicketsActivos();

        assertEquals(2, result.size());
    }

    @Test
    void buscarPorCodigo_retornaOptionalDTO() {
        Ticket ticket = new Ticket();
        ticket.setCodigoUnico("ABC123");

        when(ticketRepository.findByCodigoUnico("ABC123")).thenReturn(Optional.of(ticket));

        Optional<TicketEntradaDto> result = ticketService.buscarPorCodigo("ABC123");

        assertTrue(result.isPresent());
        assertEquals("ABC123", result.get().getCodigoUnico());
    }

    @Test
    void historialTickets_retornaTodos() {
        Ticket t1 = new Ticket();
        Ticket t2 = new Ticket();
        when(ticketRepository.findAll()).thenReturn(List.of(t1, t2));

        List<TicketEntradaDto> result = ticketService.historialTickets();

        assertEquals(2, result.size());
    }
}
