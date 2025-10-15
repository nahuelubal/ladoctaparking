package ar.edu.utn.frc.tup.ps.coreservice.services;
import ar.edu.utn.frc.tup.ps.coreservice.Dtos.TicketCreateDTO;
import ar.edu.utn.frc.tup.ps.coreservice.Dtos.TicketDTO;
import java.util.List;
import java.math.BigDecimal;
import java.util.Optional;


public interface TicketService {
    TicketDTO registrarEntrada(TicketCreateDTO dto);
    TicketDTO registrarSalida(Long ticketId);
    List<TicketDTO> listarTicketsActivos();
    Optional<TicketDTO> buscarPorCodigo(String codigoUnico);
    List<TicketDTO> historialTickets(); // todos los tickets
}


