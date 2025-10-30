package ar.edu.utn.frc.tup.ps.coreservice.services;
import ar.edu.utn.frc.tup.ps.coreservice.dto.CrearReservaRequest;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Reserva;

import java.util.List;

public interface ReservaService {
    Reserva crearReserva(CrearReservaRequest request);
    Reserva obtenerReserva(Long id);
    List<Reserva> listarReservas(Long usuarioId);
    Reserva cancelarReserva(Long id);
}

