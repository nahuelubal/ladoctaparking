package ar.edu.utn.frc.tup.ps.coreservice.services.Impl;


import ar.edu.utn.frc.tup.ps.coreservice.dtos.TicketCreateDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dtos.TicketEntradaDto;
import ar.edu.utn.frc.tup.ps.coreservice.dtos.TipoVehiculoDTO;
import ar.edu.utn.frc.tup.ps.coreservice.entities.*;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.*;
import ar.edu.utn.frc.tup.ps.coreservice.services.TicketService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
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
    private final ModelMapper modelMapper;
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

        Ticket ticket = new Ticket();
        ticket.setCodigoUnico(UUID.randomUUID().toString());
        ticket.setPatente(dto.getPatente());
        ticket.setTipoVehiculo(tipoVehiculo);
        ticket.setEspacio(espacioLibre);
        ticket.setHoraEntrada(LocalDateTime.now());
        ticket.setEstado(EstadoTicket.ACTIVO);
        ticket.setTarifaUsada(tarifaActiva);


        espacioLibre.setEstado(Espacio.EstadoEspacio.OCUPADO);
        espacioRepository.save(espacioLibre);

        Ticket saved = ticketRepository.save(ticket);
        TicketEntradaDto dtoResponse = new TicketEntradaDto();
        dtoResponse.setId(saved.getId());
        dtoResponse.setCodigoUnico(saved.getCodigoUnico());
        dtoResponse.setPatente(saved.getPatente());
        dtoResponse.setTipoVehiculo(saved.getTipoVehiculo().getNombre());
        dtoResponse.setEspacioCodigo(saved.getEspacio().getCodigo());
        dtoResponse.setHoraEntrada(saved.getHoraEntrada());
        dtoResponse.setEstado(saved.getEstado().toString());
        dtoResponse.setMontoPorHora(saved.getTarifaUsada().getMontoPorHora());
        return dtoResponse;
    }

    @Override
    public TicketEntradaDto registrarSalida(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));

        if (ticket.getHoraSalida() != null) {
            throw new RuntimeException("Ticket ya registrado como salida");
        }

        ticket.setHoraSalida(LocalDateTime.now());

        Tarifa tarifa = ticket.getTarifaUsada();
        if (tarifa != null) {
            long horas = Duration.between(ticket.getHoraEntrada(), ticket.getHoraSalida()).toHours();
            BigDecimal monto = tarifa.getMontoPorHora().multiply(BigDecimal.valueOf(horas));
            ticket.setMontoTotal(monto);
        }

        ticket.setEstado(EstadoTicket.PAGADO);

        Espacio espacio = ticket.getEspacio();
        espacio.setEstado(Espacio.EstadoEspacio.LIBRE);
        espacioRepository.save(espacio);

        Ticket saved = ticketRepository.save(ticket);
        return modelMapper.map(saved,TicketEntradaDto.class);
    }

    @Override
    public List<TicketEntradaDto> listarTicketsActivos() {
        return ticketRepository.findByEstado(EstadoTicket.ACTIVO)
                .stream().map(t -> modelMapper.map(t, TicketEntradaDto.class))
                .toList();
    }


    @Override
    public Optional<TicketEntradaDto> buscarPorCodigo(String codigoUnico) {
        return ticketRepository.findByCodigoUnico(codigoUnico)
                .map(t -> modelMapper.map(t, TicketEntradaDto.class));
    }

    @Override
    public List<TicketEntradaDto> historialTickets() {
        return ticketRepository.findAll()
                .stream().map(t -> modelMapper.map(t, TicketEntradaDto.class))
                .toList();
    }

    @Override
    public List<TipoVehiculoDTO> obtenerTiposVehiculos() {
        return tipoVehiculoRepository.findAll().stream()
                .map(tipo -> modelMapper.map(tipo, TipoVehiculoDTO.class))
                .toList();
    }

    @Override
    public Optional<TicketEntradaDto> buscarPorPatente(String patente) {
        return ticketRepository.findAll().stream()
                .filter(t -> t.getPatente().equalsIgnoreCase(patente))
                .findFirst()
                .map(t -> modelMapper.map(t, TicketEntradaDto.class));
    }


    @Override
    public Optional<TicketEntradaDto> buscarPorId(Long id) {
        return ticketRepository.findById(id)
                .map(t -> modelMapper.map(t, TicketEntradaDto.class));
    }

    @Override
    public List<TicketEntradaDto> filtrarTodos() {
        return ticketRepository.findAll()
                .stream()
                .map(t -> modelMapper.map(t, TicketEntradaDto.class))
                .toList();
    }

    @Override
    public List<TicketEntradaDto> filtrarActivos() {
        return ticketRepository.findByEstado(EstadoTicket.ACTIVO)
                .stream()
                .map(t -> modelMapper.map(t, TicketEntradaDto.class))
                .toList();
    }

    @Override
    public List<TicketEntradaDto> filtrarPagados() {
        return ticketRepository.findByEstado(EstadoTicket.PAGADO)
                .stream()
                .map(t -> modelMapper.map(t, TicketEntradaDto.class))
                .toList();
    }

    @Override
    public List<TicketEntradaDto> filtrarCancelados() {
        return ticketRepository.findByEstado(EstadoTicket.CANCELADO)
                .stream()
                .map(t -> modelMapper.map(t, TicketEntradaDto.class))
                .toList();
    }

}
