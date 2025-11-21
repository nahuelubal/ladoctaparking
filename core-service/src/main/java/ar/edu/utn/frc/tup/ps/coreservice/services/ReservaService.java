package ar.edu.utn.frc.tup.ps.coreservice.services;
import ar.edu.utn.frc.tup.ps.coreservice.dto.CrearReservaRequest;
import ar.edu.utn.frc.tup.ps.coreservice.dto.ReservaDTO;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Reserva;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservaService {
    Reserva crearReserva(CrearReservaRequest request);
    Reserva obtenerReserva(Long id);
    List<Reserva> listarReservas(Long usuarioId);
    Reserva cancelarReserva(Long id);
    Double calcularPrecioEstimado(Long tipoVehiculoId, LocalDateTime inicio, LocalDateTime fin);
    ReservaDTO modificarReserva(Long id, CrearReservaRequest request);
    boolean estaDisponible(Long espacioId, LocalDateTime inicio, LocalDateTime fin);

    boolean estaDisponibleExcluyendo(Long reservaId, Long espacioId, LocalDateTime inicio, LocalDateTime fin);
}

