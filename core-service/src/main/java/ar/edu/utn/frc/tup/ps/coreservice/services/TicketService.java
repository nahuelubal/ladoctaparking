package ar.edu.utn.frc.tup.ps.coreservice.services;
import ar.edu.utn.frc.tup.ps.coreservice.dto.TicketCreateDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.TicketEntradaDto;
import ar.edu.utn.frc.tup.ps.coreservice.dto.TipoVehiculoDTO;

import java.util.List;
import java.util.Optional;


public interface TicketService {
    TicketEntradaDto registrarEntrada(TicketCreateDTO dto);
    TicketEntradaDto registrarSalida(Long ticketId);
    TicketEntradaDto cancelarTicket(Long ticketId);

    List<TicketEntradaDto> buscarPorCodigo(String codigoUnico);
    List<TipoVehiculoDTO> obtenerTiposVehiculos();

    // 🔹 Nuevos métodos agregados:
    List<TicketEntradaDto> buscarPorPatente(String patente);
    Optional<TicketEntradaDto> buscarPorId(Long id);

    List<TicketEntradaDto> filtrarTodos();      // todos los tickets
    List<TicketEntradaDto> filtrarActivos();    // solo activos
    List<TicketEntradaDto> filtrarPagados();    // solo pagados
    List<TicketEntradaDto> filtrarCancelados(); // solo cancelados
    List<TicketEntradaDto> filtrarPendientePago();
    List<TicketEntradaDto> getTodosOrdenados(boolean soloHoy);
}


