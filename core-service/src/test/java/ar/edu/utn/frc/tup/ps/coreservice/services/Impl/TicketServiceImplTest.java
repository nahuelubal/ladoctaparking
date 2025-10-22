package ar.edu.utn.frc.tup.ps.coreservice.services.Impl;

import ar.edu.utn.frc.tup.ps.coreservice.dtos.TicketCreateDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dtos.TicketEntradaDto;
import ar.edu.utn.frc.tup.ps.coreservice.entities.*;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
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

        ticketService = new TicketServiceImpl(
                ticketRepository, tarifaRepository, espacioRepository,
                vehiculoRepository, modelMapper, tipoVehiculoRepository
        );
    }

    // -------------------- ENTRADA --------------------
    @Test
    void registrarEntrada_espacioLibre_guardarTicket() {
        Espacio espacio = new Espacio();
        espacio.setEstado(Espacio.EstadoEspacio.LIBRE);

        TicketCreateDTO dto = new TicketCreateDTO();
        dto.setPatente("ABC123");
        dto.setTipoVehiculoId(1L);

        TipoVehiculo tipo = new TipoVehiculo();
        tipo.setId(1L);

        Tarifa tarifa = new Tarifa();
        tarifa.setMontoPorHora(new BigDecimal("10"));

        when(tipoVehiculoRepository.findById(1L)).thenReturn(Optional.of(tipo));
        when(espacioRepository.findFirstByTipoVehiculoAndEstado(tipo, Espacio.EstadoEspacio.LIBRE))
                .thenReturn(Optional.of(espacio));
        when(tarifaRepository.findTopByTipoVehiculoAndActivoTrueOrderByFechaInicioDesc(tipo))
                .thenReturn(Optional.of(tarifa));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(i -> i.getArgument(0));

        TicketEntradaDto result = ticketService.registrarEntrada(dto);

        assertNotNull(result.getCodigoUnico());
        assertEquals("ABC123", result.getPatente());
        assertEquals(Espacio.EstadoEspacio.OCUPADO, espacio.getEstado());
        verify(espacioRepository).save(espacio);
        verify(ticketRepository).save(any(Ticket.class));
    }

    @Test
    void registrarEntrada_sinEspaciosDisponibles_lanzaExcepcion() {
        TicketCreateDTO dto = new TicketCreateDTO();
        dto.setPatente("XYZ999");
        dto.setTipoVehiculoId(1L);

        TipoVehiculo tipo = new TipoVehiculo();
        tipo.setId(1L);

        when(tipoVehiculoRepository.findById(1L)).thenReturn(Optional.of(tipo));
        when(espacioRepository.findFirstByTipoVehiculoAndEstado(tipo, Espacio.EstadoEspacio.LIBRE))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> ticketService.registrarEntrada(dto));

        assertEquals("No hay espacios disponibles para este tipo de vehículo", ex.getMessage());
    }

    // -------------------- SALIDA --------------------
    @Test
    void registrarSalida_ticketActivo_calculaMontoYLiberaEspacio() {
        Espacio espacio = new Espacio();
        espacio.setEstado(Espacio.EstadoEspacio.OCUPADO);

        Tarifa tarifa = new Tarifa();
        tarifa.setMontoPorHora(new BigDecimal("10"));

        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setHoraEntrada(LocalDateTime.now().minusHours(3));
        ticket.setEspacio(espacio);
        ticket.setEstado(EstadoTicket.ACTIVO);
        ticket.setTarifaUsada(tarifa);

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(i -> i.getArgument(0));

        TicketEntradaDto result = ticketService.registrarSalida(1L);

        assertEquals(EstadoTicket.PAGADO, ticket.getEstado());
        assertEquals(Espacio.EstadoEspacio.LIBRE, espacio.getEstado());
        assertNotNull(ticket.getHoraSalida());
        assertEquals(new BigDecimal("30"), ticket.getMontoTotal()); // 3 horas * 10
    }

    @Test
    void registrarSalida_ticketYaPagado_lanzaExcepcion() {
        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setHoraSalida(LocalDateTime.now());
        ticket.setEstado(EstadoTicket.PAGADO);

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> ticketService.registrarSalida(1L));

        assertEquals("Ticket ya registrado como salida", ex.getMessage());
    }

    // -------------------- LISTADOS --------------------
    @Test
    void listarTicketsActivos_retornaSoloActivos() {
        Ticket t1 = new Ticket();
        t1.setEstado(EstadoTicket.ACTIVO);
        Ticket t2 = new Ticket();
        t2.setEstado(EstadoTicket.ACTIVO);

        when(ticketRepository.findByEstado(EstadoTicket.ACTIVO)).thenReturn(List.of(t1, t2));

        List<TicketEntradaDto> result = ticketService.listarTicketsActivos();
        assertEquals(2, result.size());
    }

    @Test
    void historialTickets_retornaTodos() {
        Ticket t1 = new Ticket();
        Ticket t2 = new Ticket();

        when(ticketRepository.findAll()).thenReturn(List.of(t1, t2));

        List<TicketEntradaDto> result = ticketService.historialTickets();
        assertEquals(2, result.size());
    }

    // -------------------- BUSQUEDAS --------------------
    @Test
    void buscarPorCodigo_retornaDTO() {
        Ticket ticket = new Ticket();
        ticket.setCodigoUnico("ABC123");

        when(ticketRepository.findByCodigoUnico("ABC123")).thenReturn(Optional.of(ticket));

        Optional<TicketEntradaDto> result = ticketService.buscarPorCodigo("ABC123");

        assertTrue(result.isPresent());
        assertEquals("ABC123", result.get().getCodigoUnico());
    }

    @Test
    void buscarPorCodigo_noExiste_retornaVacio() {
        when(ticketRepository.findByCodigoUnico("XYZ999")).thenReturn(Optional.empty());

        Optional<TicketEntradaDto> result = ticketService.buscarPorCodigo("XYZ999");
        assertTrue(result.isEmpty());
    }

    @Test
    void buscarPorPatente_retornaDTO() {
        Ticket ticket = new Ticket();
        ticket.setPatente("AAA111");

        when(ticketRepository.findAll()).thenReturn(List.of(ticket));

        Optional<TicketEntradaDto> result = ticketService.buscarPorPatente("AAA111");
        assertTrue(result.isPresent());
        assertEquals("AAA111", result.get().getPatente());
    }

    @Test
    void buscarPorPatente_noExiste_retornaVacio() {
        lenient().when(ticketRepository.findAll()).thenReturn(List.of());


        Optional<TicketEntradaDto> result = ticketService.buscarPorPatente("ZZZ999");
        assertTrue(result.isEmpty());
    }

    @Test
    void buscarPorId_retornaDTO() {
        Ticket ticket = new Ticket();
        ticket.setId(1L);

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));

        Optional<TicketEntradaDto> result = ticketService.buscarPorId(1L);
        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
    }

    @Test
    void buscarPorId_noExiste_retornaVacio() {
        when(ticketRepository.findById(1L)).thenReturn(Optional.empty());

        Optional<TicketEntradaDto> result = ticketService.buscarPorId(1L);
        assertTrue(result.isEmpty());
    }

    // -------------------- FILTROS --------------------
    @Test
    void filtrarTodos_retornaTodos() {
        Ticket t1 = new Ticket();
        Ticket t2 = new Ticket();
        when(ticketRepository.findAll()).thenReturn(List.of(t1, t2));

        List<TicketEntradaDto> result = ticketService.filtrarTodos();
        assertEquals(2, result.size());
    }

    @Test
    void filtrarActivos_retornaSoloActivos() {
        Ticket t1 = new Ticket();
        t1.setEstado(EstadoTicket.ACTIVO);
        Ticket t2 = new Ticket();
        t2.setEstado(EstadoTicket.PAGADO);

        when(ticketRepository.findByEstado(EstadoTicket.ACTIVO)).thenReturn(List.of(t1));

        List<TicketEntradaDto> result = ticketService.filtrarActivos();
        assertEquals(1, result.size());
        assertEquals(EstadoTicket.ACTIVO.toString(), result.get(0).getEstado());
    }

    @Test
    void filtrarPagados_retornaSoloPagados() {
        Ticket t1 = new Ticket();
        t1.setEstado(EstadoTicket.PAGADO);

        when(ticketRepository.findByEstado(EstadoTicket.PAGADO)).thenReturn(List.of(t1));

        List<TicketEntradaDto> result = ticketService.filtrarPagados();
        assertEquals(1, result.size());
        assertEquals(EstadoTicket.PAGADO.toString(), result.get(0).getEstado());
    }

    @Test
    void filtrarCancelados_retornaSoloCancelados() {
        Ticket t1 = new Ticket();
        t1.setEstado(EstadoTicket.CANCELADO);

        when(ticketRepository.findByEstado(EstadoTicket.CANCELADO)).thenReturn(List.of(t1));

        List<TicketEntradaDto> result = ticketService.filtrarCancelados();
        assertEquals(1, result.size());
        assertEquals(EstadoTicket.CANCELADO.toString(), result.get(0).getEstado());
    }

    // -------------------- TIPOS VEHICULOS --------------------
    @Test
    void obtenerTiposVehiculos_retornaDTOs() {
        TipoVehiculo tipo = new TipoVehiculo();
        tipo.setId(1L);
        tipo.setNombre("Auto");

        when(tipoVehiculoRepository.findAll()).thenReturn(List.of(tipo));

        List<ar.edu.utn.frc.tup.ps.coreservice.dtos.TipoVehiculoDTO> result = ticketService.obtenerTiposVehiculos();
        assertEquals(1, result.size());
        assertEquals("Auto", result.get(0).getNombre());
    }
}
