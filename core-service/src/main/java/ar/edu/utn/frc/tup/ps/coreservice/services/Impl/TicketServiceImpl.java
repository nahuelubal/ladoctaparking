package ar.edu.utn.frc.tup.ps.coreservice.services.Impl;


import ar.edu.utn.frc.tup.ps.coreservice.dto.TicketCreateDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.TicketEntradaDto;
import ar.edu.utn.frc.tup.ps.coreservice.dto.TipoVehiculoDTO;
import ar.edu.utn.frc.tup.ps.coreservice.entities.*;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.*;
import ar.edu.utn.frc.tup.ps.coreservice.services.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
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

    @Override
    public TicketEntradaDto registrarEntrada(TicketCreateDTO dto) {

        TipoVehiculo tipoVehiculo = tipoVehiculoRepository.findById(dto.getTipoVehiculoId())
                .orElseThrow(() -> new RuntimeException("Tipo de vehículo no encontrado"));

        Espacio espacioLibre = espacioRepository.findFirstByTipoVehiculoAndEstado(
                tipoVehiculo,
                Espacio.EstadoEspacio.LIBRE
        ).orElseThrow(() -> new RuntimeException("No hay espacios disponibles para este tipo de vehículo"));
        Tarifa tarifaActiva = tarifaRepository.findTopByTipoVehiculoAndActivoTrueOrderByFechaInicioDesc(tipoVehiculo)
                .orElseThrow(() -> new RuntimeException("No hay tarifa activa para este tipo de vehículo"));

        String codigo = UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Ticket ticket = new Ticket();
        ticket.setCodigoUnico(codigo);
        ticket.setPatente(dto.getPatente());
        ticket.setTipoVehiculo(tipoVehiculo);
        ticket.setEspacio(espacioLibre);
        ticket.setHoraEntrada(LocalDateTime.now(ZoneId.of("America/Argentina/Buenos_Aires")));
        ticket.setEstado(EstadoTicket.ACTIVO);
        ticket.setTarifaUsada(tarifaActiva);


        espacioLibre.setEstado(Espacio.EstadoEspacio.OCUPADO);
        espacioRepository.save(espacioLibre);

        Ticket saved = ticketRepository.save(ticket);

        return convertToDto(saved);
    }

    @Override
    public TicketEntradaDto registrarSalida(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));

        if (ticket.getEstado() == EstadoTicket.PAGADO) {
            throw new RuntimeException("El ticket ya fue abonado.");
        }
        if (ticket.getHoraSalida() != null) {
            throw new RuntimeException("Ticket ya registrado como salida");
        }

        ticket.setHoraSalida(LocalDateTime.now());

        Tarifa tarifa = ticket.getTarifaUsada();
        if (tarifa != null) {
            long minutos = Duration.between(ticket.getHoraEntrada(), ticket.getHoraSalida()).toMinutes();

            long horasCompletas = minutos / 60;
            long minutosRestantes = minutos % 60;

            if (minutosRestantes > 10) {
                horasCompletas++;
            }

            if (horasCompletas == 0) {
                horasCompletas = 1;
            }

            BigDecimal monto = tarifa.getMontoPorHora().multiply(BigDecimal.valueOf(horasCompletas));
            ticket.setMontoTotal(monto);
        }

        ticket.setEstado(EstadoTicket.PAGADO);

        Espacio espacio = ticket.getEspacio();
        espacio.setEstado(Espacio.EstadoEspacio.LIBRE);
        espacioRepository.save(espacio);

        Ticket saved = ticketRepository.save(ticket);
        return convertToDto(saved);
    }



    @Override
    public Optional<TicketEntradaDto> buscarPorCodigo(String codigoUnico) {
        return ticketRepository.findByCodigoUnico(codigoUnico)
                .map(this::convertToDto);
    }


    @Override
    public List<TipoVehiculoDTO> obtenerTiposVehiculos() {
        return tipoVehiculoRepository.findAll().stream()
                .map(tv -> new TipoVehiculoDTO(
                        tv.getId(),
                        tv.getNombre()
                ))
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
        return ticketRepository.findById(id)
                .map(this::convertToDto);
    }

    @Override
    public List<TicketEntradaDto> filtrarTodos() {
        return ticketRepository.findAll()
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    @Override
    public List<TicketEntradaDto> filtrarActivos() {
        return ticketRepository.findByEstado(EstadoTicket.ACTIVO)
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    @Override
    public List<TicketEntradaDto> filtrarPagados() {
        return ticketRepository.findByEstado(EstadoTicket.PAGADO)
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    @Override
    public List<TicketEntradaDto> filtrarCancelados() {
        return ticketRepository.findByEstado(EstadoTicket.CANCELADO)
                .stream()
                .map(this::convertToDto)
                .toList();
    }
    private TicketEntradaDto convertToDto(Ticket t) {
        TicketEntradaDto dto = new TicketEntradaDto();
        dto.setId(t.getId());
        dto.setCodigoUnico(t.getCodigoUnico());
        dto.setPatente(t.getPatente());
        dto.setHoraEntrada(t.getHoraEntrada());
        dto.setEstado(t.getEstado() != null ? t.getEstado().name() : null);

        if (t.getTipoVehiculo() != null) {
            dto.setTipoVehiculo(t.getTipoVehiculo().getNombre());
        }

        if (t.getEspacio() != null) {
            dto.setEspacioCodigo(t.getEspacio().getCodigo());
        }

        if (t.getTarifaUsada() != null) {
            dto.setMontoPorHora(t.getTarifaUsada().getMontoPorHora());
        }

        return dto;
    }
}
