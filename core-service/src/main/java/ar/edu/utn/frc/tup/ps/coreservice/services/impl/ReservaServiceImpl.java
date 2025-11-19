package ar.edu.utn.frc.tup.ps.coreservice.services.impl;
import ar.edu.utn.frc.tup.ps.coreservice.dto.CrearReservaRequest;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Espacio;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Reserva;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Tarifa;
import ar.edu.utn.frc.tup.ps.coreservice.entities.TipoVehiculo;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.EspacioRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.ReservaRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.TarifaRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.TipoVehiculoRepository;
import ar.edu.utn.frc.tup.ps.coreservice.services.ReservaNotificationService;
import ar.edu.utn.frc.tup.ps.coreservice.services.ReservaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservaServiceImpl implements ReservaService {

    private final ReservaRepository reservaRepository;
    private final EspacioRepository espacioRepository;
    private final TipoVehiculoRepository tipoVehiculoRepository;
    private final ReservaNotificationService reservaNotificationService;
    private final TarifaRepository tarifaRepository;

    @Override
    @Transactional
    public Reserva crearReserva(CrearReservaRequest req) {

        // 🧩 Validaciones previas
        if (req.getEspacioId() == null || req.getTipoVehiculoId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe enviar espacioId y tipoVehiculoId");
        }

        // ⚙️ Referencias administradas (evita detached entities)
        Espacio espacio = espacioRepository.getReferenceById(req.getEspacioId());
        TipoVehiculo tipoVehiculo = tipoVehiculoRepository.getReferenceById(req.getTipoVehiculoId());

        // 🔍 Validación: espacio disponible
        var solapadas = reservaRepository.findReservasSuperpuestas(
                req.getEspacioId(), req.getFechaInicio(), req.getFechaFin());
        if (!solapadas.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El espacio ya está reservado en ese horario");
        }

        // 🧱 Crear reserva
        Reserva r = new Reserva();
        r.setUsuarioId(req.getUsuarioId());
        r.setEspacio(espacio);
        r.setTipoVehiculo(tipoVehiculo);
        r.setFechaInicio(req.getFechaInicio());
        r.setFechaFin(req.getFechaFin());
        r.setEstado(Reserva.EstadoReserva.ACTIVA);

        // 👇 Aseguramos compatibilidad con la columna NOT NULL en BD
        if (req.getPatente() == null || req.getPatente().isBlank()) {
            r.setPatente("SIN-PATENTE"); // evita null constraint
        } else {
            r.setPatente(req.getPatente().trim().toUpperCase());
        }

        Reserva saved = reservaRepository.saveAndFlush(r);

        // 📧 Intentamos enviar notificación (sin romper si falla)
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
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva no encontrada"));
    }
    public boolean tieneReservaActiva(String patente) {
        return reservaRepository.findReservaActiva(patente, LocalDateTime.now()).isPresent();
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
        Reserva saved = reservaRepository.saveAndFlush(r);

        try {
            reservaNotificationService.sendCancelacion(saved);
        } catch (Exception e) {
            System.err.println("⚠ No se pudo enviar la notificación de cancelación: " + e.getMessage());
        }

        return saved;
    }

    @Override
    public Double calcularPrecioEstimado(Long tipoVehiculoId, LocalDateTime inicio, LocalDateTime fin) {
        if (inicio == null || fin == null || tipoVehiculoId == null)
            throw new IllegalArgumentException("Parámetros inválidos para cálculo de precio");

        long horas = Duration.between(inicio, fin).toHours();
        if (horas <= 0) return 0.0;

        TipoVehiculo tipoVehiculo = tipoVehiculoRepository.findById(tipoVehiculoId)
                .orElseThrow(() -> new RuntimeException("Tipo de vehículo no encontrado"));

        // ✅ usamos tu método existente (vigente en la fecha de inicio)
        Tarifa tarifa = tarifaRepository.findVigenteByTipoVehiculo(tipoVehiculo, inicio)
                .orElseThrow(() -> new RuntimeException("No hay tarifa vigente para este tipo de vehículo"));

        return tarifa.getMontoPorHora()
                .multiply(BigDecimal.valueOf(horas))
                .doubleValue();

    }
}
