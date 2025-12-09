package ar.edu.utn.frc.tup.ps.coreservice.services.impl;

import ar.edu.utn.frc.tup.ps.coreservice.dto.TicketCreateDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.TicketEntradaDto;
import ar.edu.utn.frc.tup.ps.coreservice.entities.*;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.*;

import ar.edu.utn.frc.tup.ps.coreservice.services.EmailService;
import ar.edu.utn.frc.tup.ps.coreservice.services.NotificacionInAppService;
import ar.edu.utn.frc.tup.ps.coreservice.services.NotificacionService;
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
    private TipoVehiculoRepository tipoVehiculoRepository;
    private UserServiceClient userServiceClient;
    private EmailService emailService;
    private PagoRepository pagoRepository;
    private ReservaRepository reservaRepository;

    private TicketServiceImpl ticketService;
    private NotificacionService notificacionService;

    private NotificacionInAppService notificacionInAppService;


    @BeforeEach
    void setUp() {
        ticketRepository = mock(TicketRepository.class);
        tarifaRepository = mock(TarifaRepository.class);
        espacioRepository = mock(EspacioRepository.class);
        vehiculoRepository = mock(VehiculoRepository.class);
        tipoVehiculoRepository = mock(TipoVehiculoRepository.class);
        userServiceClient = mock(UserServiceClient.class);
        pagoRepository = mock(PagoRepository.class);
        reservaRepository = mock(ReservaRepository.class);
        notificacionService = mock(NotificacionService.class);
        notificacionInAppService = mock(NotificacionInAppService.class);

        ticketService = new TicketServiceImpl(
                ticketRepository,
                tarifaRepository,
                espacioRepository,
                vehiculoRepository,
                tipoVehiculoRepository,
                userServiceClient,
                pagoRepository,
                reservaRepository,
                notificacionService,
                notificacionInAppService
        );
    }


    // -------------------------------------------------------------------------
    // REGISTRAR ENTRADA
    // -------------------------------------------------------------------------

    @Test
    void registrarEntrada_conReservaActiva_marcaEsReservaTrue() {
        Espacio espacio = new Espacio();
        espacio.setEstado(Espacio.EstadoEspacio.LIBRE);

        TicketCreateDTO dto = new TicketCreateDTO();
        dto.setPatente("ABC123");
        dto.setTipoVehiculoId(1L);

        TipoVehiculo tipo = new TipoVehiculo();
        tipo.setId(1L);

        Tarifa tarifa = new Tarifa();
        tarifa.setMontoPorHora(new BigDecimal("10"));

        Reserva reserva = new Reserva();

        when(tipoVehiculoRepository.findById(1L)).thenReturn(Optional.of(tipo));
        when(espacioRepository.findFirstByTipoVehiculoAndEstado(tipo, Espacio.EstadoEspacio.LIBRE)).thenReturn(Optional.of(espacio));
        when(tarifaRepository.findTopByTipoVehiculoAndActivoTrueOrderByFechaInicioDesc(tipo)).thenReturn(Optional.of(tarifa));
        when(reservaRepository.findReservaActiva(eq("ABC123"), any(LocalDateTime.class))).thenReturn(Optional.of(reserva));

        when(ticketRepository.save(any(Ticket.class))).thenAnswer(i -> i.getArgument(0));

        TicketEntradaDto result = ticketService.registrarEntrada(dto);

        assertTrue(result.isEsReserva());
    }

    @Test
    void registrarEntrada_sinReservaActiva_marcaEsReservaFalse() {
        Espacio espacio = new Espacio();
        espacio.setEstado(Espacio.EstadoEspacio.LIBRE);

        TicketCreateDTO dto = new TicketCreateDTO();
        dto.setPatente("NO-RES-001");
        dto.setTipoVehiculoId(1L);

        TipoVehiculo tipo = new TipoVehiculo();
        tipo.setId(1L);

        Tarifa tarifa = new Tarifa();
        tarifa.setMontoPorHora(new BigDecimal("10"));

        when(tipoVehiculoRepository.findById(1L)).thenReturn(Optional.of(tipo));
        when(espacioRepository.findFirstByTipoVehiculoAndEstado(tipo, Espacio.EstadoEspacio.LIBRE)).thenReturn(Optional.of(espacio));
        when(tarifaRepository.findTopByTipoVehiculoAndActivoTrueOrderByFechaInicioDesc(tipo)).thenReturn(Optional.of(tarifa));
        when(reservaRepository.findReservaActiva(eq("NO-RES-001"), any(LocalDateTime.class))).thenReturn(Optional.empty());

        when(ticketRepository.save(any(Ticket.class))).thenAnswer(i -> i.getArgument(0));

        TicketEntradaDto result = ticketService.registrarEntrada(dto);

        assertFalse(result.isEsReserva());
    }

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
        when(espacioRepository.findFirstByTipoVehiculoAndEstado(tipo, Espacio.EstadoEspacio.LIBRE)).thenReturn(Optional.of(espacio));
        when(tarifaRepository.findTopByTipoVehiculoAndActivoTrueOrderByFechaInicioDesc(tipo)).thenReturn(Optional.of(tarifa));
        when(reservaRepository.findReservaActiva(eq("ABC123"), any(LocalDateTime.class))).thenReturn(Optional.empty());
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
        when(espacioRepository.findFirstByTipoVehiculoAndEstado(tipo, Espacio.EstadoEspacio.LIBRE)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> ticketService.registrarEntrada(dto));

        assertEquals("No hay espacios disponibles para este tipo de vehículo", ex.getMessage());
    }

    // -------------------------------------------------------------------------
    // REGISTRAR SALIDA
    // -------------------------------------------------------------------------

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
        when(ticketRepository.saveAndFlush(any(Ticket.class))).thenAnswer(i -> i.getArgument(0));

        TicketEntradaDto result = ticketService.registrarSalida(1L);

        assertEquals(Espacio.EstadoEspacio.LIBRE, espacio.getEstado());
        assertNotNull(ticket.getHoraSalida());
        assertEquals(new BigDecimal("30"), ticket.getMontoTotal());
    }

    @Test
    void registrarSalida_ticketYaPagado_lanzaExcepcion() {
        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setHoraSalida(LocalDateTime.now());
        ticket.setEstado(EstadoTicket.PAGADO);

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> ticketService.registrarSalida(1L));

        assertEquals("El ticket ya fue abonado.", ex.getMessage());
    }

    // -------------------------------------------------------------------------
    // BUSQUEDAS
    // -------------------------------------------------------------------------

    @Test
    void buscarPorPatente_retornaDTO() {
        Ticket ticket = new Ticket();
        ticket.setPatente("AAA111");

        when(ticketRepository.findAll()).thenReturn(List.of(ticket));

        List<TicketEntradaDto> result = ticketService.buscarPorPatente("AAA111");

        assertFalse(result.isEmpty());
        assertEquals("AAA111", result.get(0).getPatente());
    }

    @Test
    void buscarPorPatente_noExiste_retornaVacio() {
        when(ticketRepository.findAll()).thenReturn(List.of());

        List<TicketEntradaDto> result = ticketService.buscarPorPatente("ZZZ999");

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

    // -------------------------------------------------------------------------
    // FILTROS
    // -------------------------------------------------------------------------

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

    // -------------------------------------------------------------------------
    // TIPOS DE VEHICULOS
    // -------------------------------------------------------------------------

    @Test
    void obtenerTiposVehiculos_retornaDTOs() {
        TipoVehiculo tipo = new TipoVehiculo();
        tipo.setId(1L);
        tipo.setNombre("Auto");

        when(tipoVehiculoRepository.findAll()).thenReturn(List.of(tipo));

        var result = ticketService.obtenerTiposVehiculos();

        assertEquals(1, result.size());
        assertEquals("Auto", result.get(0).getNombre());
    }
}
