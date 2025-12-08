package ar.edu.utn.frc.tup.ps.coreservice.services.impl;

import ar.edu.utn.frc.tup.ps.coreservice.dto.NotificacionCreateDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.TicketCreateDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.TicketEntradaDto;
import ar.edu.utn.frc.tup.ps.coreservice.dto.TipoVehiculoDTO;
import ar.edu.utn.frc.tup.ps.coreservice.entities.*;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.*;
import ar.edu.utn.frc.tup.ps.coreservice.services.EmailService;
import ar.edu.utn.frc.tup.ps.coreservice.services.NotificacionInAppService;
import ar.edu.utn.frc.tup.ps.coreservice.services.NotificacionService;
import ar.edu.utn.frc.tup.ps.coreservice.services.TicketService;
import ar.edu.utn.frc.tup.ps.coreservice.utils.EmailTemplateUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {

    private final TicketRepository ticketRepository;
    private final TarifaRepository tarifaRepository;
    private final EspacioRepository espacioRepository;
    private final VehiculoRepository vehiculoRepository;
    private final TipoVehiculoRepository tipoVehiculoRepository;
    private final UserServiceClient userServiceClient;
    private final PagoRepository pagoRepository;
    private final ReservaRepository reservaRepository;
    private final NotificacionService notificacionService;
    private final NotificacionInAppService notificacionInAppService;


    // ===============================================================
    // REGISTRAR ENTRADA
    // ===============================================================
    @Override
    @Transactional
    public TicketEntradaDto registrarEntrada(TicketCreateDTO dto) {

        TipoVehiculo tipoVehiculo = tipoVehiculoRepository.findById(dto.getTipoVehiculoId())
                .orElseThrow(() -> new RuntimeException("Tipo de vehículo no encontrado"));

        boolean patenteOcupada = ticketRepository.existsByPatenteAndEstadoIn(
                dto.getPatente(),
                List.of(EstadoTicket.ACTIVO, EstadoTicket.PENDIENTE_PAGO)
        );

        if (patenteOcupada) {
            throw new RuntimeException("Ya existe un vehículo ingresado con esa patente.");
        }

        LocalDateTime ahora = LocalDateTime.now(ZoneId.of("America/Argentina/Buenos_Aires"));

        var reservaOpt = reservaRepository.findReservaActiva(dto.getPatente(), ahora);

        Espacio espacioAUsar;
        boolean esReserva = reservaOpt.isPresent();
        Long userId = null;

        if (esReserva) {
            Reserva reserva = reservaOpt.get();
            espacioAUsar = reserva.getEspacio();
            userId = reserva.getUsuarioId();
            if (espacioAUsar.getEstado() == Espacio.EstadoEspacio.OCUPADO) {
                throw new RuntimeException("El espacio reservado ya está ocupado.");
            }

            reserva.setEstado(Reserva.EstadoReserva.FINALIZADA);
            reservaRepository.save(reserva);

        } else {
            espacioAUsar = espacioRepository.findFirstByTipoVehiculoAndEstado(
                    tipoVehiculo, Espacio.EstadoEspacio.LIBRE
            ).orElseThrow(() -> new RuntimeException("No hay espacios disponibles para este tipo de vehículo"));
        }

        Tarifa tarifaActiva = tarifaRepository.findTopByTipoVehiculoAndActivoTrueOrderByFechaInicioDesc(tipoVehiculo)
                .orElseThrow(() -> new RuntimeException("No hay tarifa activa para este tipo de vehículo"));

        Ticket ticket = new Ticket();
        ticket.setCodigoUnico(UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        ticket.setPatente(dto.getPatente());
        ticket.setTipoVehiculo(tipoVehiculo);
        ticket.setEspacio(espacioAUsar);
        ticket.setHoraEntrada(ahora);
        ticket.setEstado(EstadoTicket.ACTIVO);
        ticket.setTarifaUsada(tarifaActiva);
        ticket.setEsReserva(esReserva);
        ticket.setUsuarioId(userId);

        espacioAUsar.setEstado(Espacio.EstadoEspacio.OCUPADO);
        espacioRepository.save(espacioAUsar);

        Ticket saved = ticketRepository.save(ticket);
        if (saved.getUsuarioId() != null) {
            notificacionInAppService.crear(
                    saved.getUsuarioId(),
                    "CLIENTE",
                    "Se registró tu entrada al estacionamiento."
            );
        }


        // ===============================================================
        // NOTIFICACIÓN HTML — ENTRADA
        // ===============================================================
        if (saved.getUsuarioId() != null) {
            var usuario = userServiceClient.obtenerUsuarioPorId(saved.getUsuarioId());

            if (usuario != null && usuario.getEmail() != null) {

                String contenido = """
                        <p><b>Código:</b> %s</p>
                        <p><b>Patente:</b> %s</p>
                        <p><b>Espacio:</b> %s</p>
                        <p><b>Hora entrada:</b> %s</p>
                        """.formatted(
                        saved.getCodigoUnico(),
                        saved.getPatente(),
                        saved.getEspacio().getCodigo(),
                        saved.getHoraEntrada()
                );

                String html = EmailTemplateUtil.plantillaLaDocta(
                        "Ingreso registrado",
                        "Se registró tu ingreso al estacionamiento.",
                        contenido
                );

                notificacionService.crear(
                        NotificacionCreateDTO.builder()
                                .destinatario(usuario.getEmail())
                                .asunto("Ingreso registrado - La Docta Parking")
                                .cuerpo(html)
                                .tipo("TICKET_INGRESO")
                                .usuarioId(usuario.getId())
                                .enviarAhora(true)
                                .build()
                );
            }
        }


        return convertToDto(saved);
    }

    // ===============================================================
    // REGISTRAR SALIDA
    // ===============================================================
    @Transactional
    public TicketEntradaDto registrarSalida(Long ticketId) {

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));

        if (ticket.getEstado() == EstadoTicket.PAGADO) {
            throw new RuntimeException("El ticket ya fue abonado.");
        }

        if (ticket.getEstado() == EstadoTicket.PENDIENTE_PAGO) {
            return convertToDto(ticket);
        }

        if (ticket.getHoraSalida() != null) {
            throw new RuntimeException("Ticket ya registrado como salida");
        }

        ticket.setHoraSalida(LocalDateTime.now((ZoneId.of("America/Argentina/Buenos_Aires"))));

        Tarifa tarifa = ticket.getTarifaUsada();
        if (tarifa != null) {
            long minutos = Duration.between(ticket.getHoraEntrada(), ticket.getHoraSalida()).toMinutes();
            long horasCompletas = Math.max(1, (minutos + 59) / 60);
            BigDecimal monto = tarifa.getMontoPorHora().multiply(BigDecimal.valueOf(horasCompletas));
            ticket.setMontoTotal(monto);
        }

        ticket.setEstado(EstadoTicket.PENDIENTE_PAGO);

        Espacio espacio = ticket.getEspacio();
        espacio.setEstado(Espacio.EstadoEspacio.LIBRE);
        espacioRepository.save(espacio);

        Ticket saved = ticketRepository.saveAndFlush(ticket);
        if (saved.getUsuarioId() != null) {
            notificacionInAppService.crear(
                    saved.getUsuarioId(),
                    "CLIENTE",
                    "Tu salida fue registrada. Tienes un pago pendiente."
            );
        }


        // ===============================================================
        // NOTIFICACIÓN HTML — SALIDA
        // ===============================================================
        if (saved.getUsuarioId() != null) {
            var usuario = userServiceClient.obtenerUsuarioPorId(saved.getUsuarioId());

            if (usuario != null && usuario.getEmail() != null) {

                String contenido = """
                        <p><b>Código:</b> %s</p>
                        <p><b>Monto total:</b> $%s</p>
                        <p><b>Hora salida:</b> %s</p>
                        """.formatted(
                        saved.getCodigoUnico(),
                        saved.getMontoTotal(),
                        saved.getHoraSalida()
                );

                String html = EmailTemplateUtil.plantillaLaDocta(
                        "Salida registrada",
                        "Tu salida fue procesada correctamente.",
                        contenido
                );

                notificacionService.crear(
                        NotificacionCreateDTO.builder()
                                .destinatario(usuario.getEmail())
                                .asunto("Salida registrada - La Docta Parking")
                                .cuerpo(html)
                                .tipo("TICKET_SALIDA")
                                .usuarioId(usuario.getId())
                                .enviarAhora(true)
                                .build()
                );
            }
        }

        return convertToDto(saved);
    }

    // ===============================================================
    // CANCELAR TICKET
    // ===============================================================
    @Override
    public TicketEntradaDto cancelarTicket(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));

        if (ticket.getEstado() == EstadoTicket.PAGADO) {
            throw new RuntimeException("No se puede cancelar un ticket ya pagado.");
        }

        List<Pago> pagosPendientes = pagoRepository.findByTicketIdAndEstado(ticketId, EstadoPago.PENDIENTE);
        pagosPendientes.forEach(p -> p.setEstado(EstadoPago.FALLIDO));
        if (!pagosPendientes.isEmpty()) {
            pagoRepository.saveAll(pagosPendientes);
        }

        Espacio espacio = ticket.getEspacio();
        if (espacio != null) {
            espacio.setEstado(Espacio.EstadoEspacio.LIBRE);
            espacioRepository.save(espacio);
        }

        ticket.setEstado(EstadoTicket.CANCELADO);
        ticketRepository.save(ticket);
        return convertToDto(ticket);
    }

    // ===============================================================
    // LISTADOS / FILTROS
    // ===============================================================

    @Override
    public List<TicketEntradaDto> buscarPorCodigo(String codigoUnico) {
        return ticketRepository.findAll().stream()
                .filter(t -> t.getCodigoUnico() != null &&
                        t.getCodigoUnico().toLowerCase().startsWith(codigoUnico.toLowerCase()))
                .map(this::convertToDto)
                .toList();
    }

    @Override
    public List<TipoVehiculoDTO> obtenerTiposVehiculos() {
        return tipoVehiculoRepository.findAll().stream()
                .map(tv -> new TipoVehiculoDTO(tv.getId(), tv.getNombre()))
                .toList();
    }

    @Override
    public List<TicketEntradaDto> buscarPorPatente(String patente) {
        return ticketRepository.findAll().stream()
                .filter(t -> t.getPatente() != null &&
                        t.getPatente().toLowerCase().startsWith(patente.toLowerCase()))
                .map(this::convertToDto)
                .toList();
    }

    @Override
    public Optional<TicketEntradaDto> buscarPorId(Long id) {
        return ticketRepository.findById(id).map(this::convertToDto);
    }

    @Override
    public List<TicketEntradaDto> filtrarTodos() {
        return ticketRepository.findAll().stream().map(this::convertToDto).toList();
    }

    @Override
    public List<TicketEntradaDto> filtrarActivos() {
        return ticketRepository.findByEstado(EstadoTicket.ACTIVO)
                .stream().map(this::convertToDto).toList();
    }

    @Override
    public List<TicketEntradaDto> filtrarPagados() {
        return ticketRepository.findByEstado(EstadoTicket.PAGADO)
                .stream().map(this::convertToDto).toList();
    }

    @Override
    public List<TicketEntradaDto> filtrarCancelados() {
        return ticketRepository.findByEstado(EstadoTicket.CANCELADO)
                .stream().map(this::convertToDto).toList();
    }

    @Override
    public List<TicketEntradaDto> filtrarPendientePago() {
        return ticketRepository.findByEstado(EstadoTicket.PENDIENTE_PAGO)
                .stream().map(this::convertToDto).toList();
    }

    @Override
    public List<TicketEntradaDto> getTodosOrdenados(boolean soloHoy) {
        List<Ticket> tickets;

        if (soloHoy) {
            LocalDate hoy = LocalDate.now(ZoneId.of("America/Argentina/Buenos_Aires"));
            LocalDateTime desde = hoy.atStartOfDay();
            LocalDateTime hasta = hoy.plusDays(1).atStartOfDay();
            tickets = ticketRepository.findBetweenDates(desde, hasta);
        } else {
            tickets = ticketRepository.findAll();
        }

        LocalDateTime ahora = LocalDateTime.now(ZoneId.of("America/Argentina/Buenos_Aires"));

        tickets.sort(Comparator
                .comparing((Ticket t) -> t.getEstado() != EstadoTicket.ACTIVO)
                .thenComparing(t -> {
                    LocalDateTime ref = (t.getHoraSalida() != null) ? t.getHoraSalida() : t.getHoraEntrada();
                    return ref == null ? Duration.ofDays(9999) : Duration.between(ref, ahora).abs();
                })
        );

        return tickets.stream().map(this::convertToDto).toList();
    }

    // ===============================================================
    // DTO MAPPER
    // ===============================================================
    private TicketEntradaDto convertToDto(Ticket t) {
        TicketEntradaDto dto = new TicketEntradaDto();
        dto.setId(t.getId());
        dto.setCodigoUnico(t.getCodigoUnico());
        dto.setPatente(t.getPatente());
        dto.setHoraEntrada(t.getHoraEntrada());
        dto.setHoraSalida(t.getHoraSalida());
        dto.setMontoTotal(t.getMontoTotal());
        dto.setEstado(t.getEstado() != null ? t.getEstado().name() : null);

        if (t.getTipoVehiculo() != null)
            dto.setTipoVehiculo(t.getTipoVehiculo().getNombre());

        if (t.getEspacio() != null)
            dto.setEspacioCodigo(t.getEspacio().getCodigo());

        if (t.getTarifaUsada() != null)
            dto.setMontoPorHora(t.getTarifaUsada().getMontoPorHora());

        dto.setUsuarioId(t.getUsuarioId());
        dto.setEsReserva(Boolean.TRUE.equals(t.getEsReserva()));

        return dto;
    }
}
