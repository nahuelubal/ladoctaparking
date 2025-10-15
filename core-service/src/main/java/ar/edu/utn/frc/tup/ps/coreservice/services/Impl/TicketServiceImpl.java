package ar.edu.utn.frc.tup.ps.coreservice.services.Impl;

import ar.edu.utn.frc.tup.ps.coreservice.Dtos.TicketCreateDTO;
import ar.edu.utn.frc.tup.ps.coreservice.Dtos.TicketDTO;
import ar.edu.utn.frc.tup.ps.coreservice.entities.*;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.EspacioRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.TarifaRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.TicketRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.VehiculoRepository;
import ar.edu.utn.frc.tup.ps.coreservice.services.TicketService;
import jakarta.transaction.Transactional;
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
    private ModelMapper modelMapper;

    @Override
    public TicketDTO registrarEntrada(TicketCreateDTO dto) {
        Espacio espacio = espacioRepository.findById(dto.getEspacioId())
                .orElseThrow(() -> new RuntimeException("Espacio no encontrado"));
        if(espacio.getEstado() != Espacio.EstadoEspacio.LIBRE) {
            throw new RuntimeException("El espacio no está libre");
        }

        Ticket ticket = new Ticket();
        ticket.setCodigoUnico(UUID.randomUUID().toString());
        ticket.setPatente(dto.getPatente());
        ticket.setTipoVehiculo(new TipoVehiculo(dto.getTipoVehiculoId(), null));
        ticket.setEspacio(espacio);
        ticket.setHoraEntrada(LocalDateTime.now());
        ticket.setEstado(EstadoTicket.ACTIVO);
        // Marcar espacio como ocupado
        espacio.setEstado(Espacio.EstadoEspacio.OCUPADO);
        espacioRepository.save(espacio);

        Ticket saved = ticketRepository.save(ticket);
        return modelMapper.map(saved, TicketDTO.class);
    }



    @Override
    public TicketDTO registrarSalida(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));
        if(ticket.getHoraSalida() != null) {
            throw new RuntimeException("Ticket ya registrado como salida");
        }

        ticket.setHoraSalida(LocalDateTime.now());

        // Calcular tarifa según tipo de vehiculo y horas/días
        Tarifa tarifa = ticket.getTarifaUsada();
        if(tarifa != null) {
            long horas = Duration.between(ticket.getHoraEntrada(), ticket.getHoraSalida()).toHours();
            BigDecimal monto = tarifa.getMontoPorHora().multiply(BigDecimal.valueOf(horas));
            ticket.setMontoTotal(monto);
        }

        ticket.setEstado(EstadoTicket.PAGADO);

        // Liberar espacio
        Espacio espacio = ticket.getEspacio();
        espacio.setEstado(Espacio.EstadoEspacio.LIBRE);
        espacioRepository.save(espacio);

        Ticket saved = ticketRepository.save(ticket);
        return modelMapper.map(saved, TicketDTO.class);
    }

    @Override
    public List<TicketDTO> listarTicketsActivos() {
        return ticketRepository.findByEstado(EstadoTicket.ACTIVO)
                .stream().map(t -> modelMapper.map(t, TicketDTO.class))
                .toList();
    }

    @Override
    public Optional<TicketDTO> buscarPorCodigo(String codigoUnico) {
        return ticketRepository.findByCodigoUnico(codigoUnico)
                .map(t -> modelMapper.map(t, TicketDTO.class));
    }

    @Override
    public List<TicketDTO> historialTickets() {
        return ticketRepository.findAll()
                .stream().map(t -> modelMapper.map(t, TicketDTO.class))
                .toList();
    }
}

