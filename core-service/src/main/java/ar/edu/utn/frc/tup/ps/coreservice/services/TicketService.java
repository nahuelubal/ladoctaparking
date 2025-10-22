package ar.edu.utn.frc.tup.ps.coreservice.services;
import ar.edu.utn.frc.tup.ps.coreservice.dtos.TicketCreateDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dtos.TicketEntradaDto;
import ar.edu.utn.frc.tup.ps.coreservice.dtos.TipoVehiculoDTO;

import java.util.List;
import java.util.Optional;


public interface TicketService {
    TicketEntradaDto registrarEntrada(TicketCreateDTO dto);
    TicketEntradaDto registrarSalida(Long ticketId);
    List<TicketEntradaDto> listarTicketsActivos();
    Optional<TicketEntradaDto> buscarPorCodigo(String codigoUnico);
    List<TicketEntradaDto> historialTickets(); // todos los tickets

    List<TipoVehiculoDTO> obtenerTiposVehiculos();
}


