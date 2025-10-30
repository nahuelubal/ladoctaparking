package ar.edu.utn.frc.tup.ps.coreservice.services.impl;

import ar.edu.utn.frc.tup.ps.coreservice.dto.CrearReservaRequest;
import ar.edu.utn.frc.tup.ps.coreservice.entities.*;

import ar.edu.utn.frc.tup.ps.coreservice.repositories.EspacioRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.ReservaRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.TipoVehiculoRepository;
import ar.edu.utn.frc.tup.ps.coreservice.services.ReservaNotificationService;
import ar.edu.utn.frc.tup.ps.coreservice.services.ReservaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservaServiceImpl implements ReservaService {

    private final ReservaRepository reservaRepository;
    private final EspacioRepository espacioRepository;
    private final TipoVehiculoRepository tipoVehiculoRepository;
    private final ReservaNotificationService reservaNotificationService; // 👈 agregado

    @Override
    @Transactional
    public Reserva crearReserva(CrearReservaRequest req) {
        Espacio espacio = espacioRepository.findById(req.getEspacioId())
                .orElseThrow(() -> new RuntimeException("Espacio no encontrado"));
        TipoVehiculo tipoVehiculo = tipoVehiculoRepository.findById(req.getTipoVehiculoId())
                .orElseThrow(() -> new RuntimeException("Tipo de vehículo no encontrado"));

        // Validación: espacio disponible
        var solapadas = reservaRepository.findReservasSuperpuestas(
                req.getEspacioId(), req.getFechaInicio(), req.getFechaFin());
        if (!solapadas.isEmpty()) {
            throw new RuntimeException("El espacio ya está reservado en ese horario");
        }

        Reserva r = new Reserva();
        r.setUsuarioId(req.getUsuarioId());
        r.setEspacio(espacio);
        r.setTipoVehiculo(tipoVehiculo);
        r.setFechaInicio(req.getFechaInicio());
        r.setFechaFin(req.getFechaFin());
        r.setEstado(Reserva.EstadoReserva.ACTIVA);

        Reserva saved = reservaRepository.save(r);

        // 👇 Notificación de confirmación
        try {
            reservaNotificationService.sendConfirmacion(saved);
        } catch (Exception e) {
            System.err.println("⚠ No se pudo enviar la notificación de confirmación: " + e.getMessage());
        }

        return saved;
    }

    @Override
    public Reserva obtenerReserva(Long id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));
    }

    @Override
    public List<Reserva> listarReservas(Long usuarioId) {
        return usuarioId != null
                ? reservaRepository.findByUsuarioId(usuarioId)
                : reservaRepository.findAll();
    }

    @Override
    @Transactional
    public Reserva cancelarReserva(Long id) {
        Reserva r = obtenerReserva(id);
        r.setEstado(Reserva.EstadoReserva.CANCELADA);

        Reserva saved = reservaRepository.save(r);

        // 👇 Notificación de cancelación
        try {
            reservaNotificationService.sendCancelacion(saved);
        } catch (Exception e) {
            System.err.println("⚠ No se pudo enviar la notificación de cancelación: " + e.getMessage());
        }

        return saved;
    }
}
