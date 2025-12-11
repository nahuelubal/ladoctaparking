package ar.edu.utn.frc.tup.ps.coreservice.services.impl;
import ar.edu.utn.frc.tup.ps.coreservice.dto.CrearReservaRequest;
import ar.edu.utn.frc.tup.ps.coreservice.dto.ReservaDTO;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Espacio;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Reserva;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Tarifa;
import ar.edu.utn.frc.tup.ps.coreservice.entities.TipoVehiculo;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.EspacioRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.ReservaRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.TarifaRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.TipoVehiculoRepository;
import ar.edu.utn.frc.tup.ps.coreservice.services.NotificacionInAppService;
import ar.edu.utn.frc.tup.ps.coreservice.services.ReservaNotificationService;
import ar.edu.utn.frc.tup.ps.coreservice.services.ReservaService;
import lombok.RequiredArgsConstructor;
import org.springframework.cglib.core.Local;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservaServiceImpl implements ReservaService {

    private final ReservaRepository reservaRepository;
    private final EspacioRepository espacioRepository;
    private final TipoVehiculoRepository tipoVehiculoRepository;
    private final ReservaNotificationService reservaNotificationService;
    private final TarifaRepository tarifaRepository;
    private final NotificacionInAppService notificacionInAppService;


    // ============================================================
    // =                   CREAR RESERVA                          =
    // ============================================================
    @Override
    @Transactional
    public Reserva crearReserva(CrearReservaRequest req) {

        if (req.getEspacioId() == null || req.getTipoVehiculoId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe enviar espacioId y tipoVehiculoId");
        }

        Espacio espacio = espacioRepository.findById(req.getEspacioId())
                .orElseThrow(() -> new RuntimeException("Espacio no encontrado"));

        TipoVehiculo tipoVehiculo = tipoVehiculoRepository.findById(req.getTipoVehiculoId())
                .orElseThrow(() -> new RuntimeException("Tipo de vehículo no encontrado"));

        LocalDateTime ahora = LocalDateTime.now(ZoneId.of("America/Argentina/Buenos_Aires"));
        LocalDateTime inicio = req.getFechaInicio();
        LocalDateTime fin = req.getFechaFin();

        if (inicio == null || fin == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe enviar fechaInicio y fechaFin");
        }

        if (inicio.isBefore(ahora)) {
            inicio = redondearALaSiguienteMediaHora(ahora);
        }

        if (!fin.isAfter(inicio)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha de fin debe ser posterior a inicio.");
        }

        req.setFechaInicio(inicio);
        req.setFechaFin(fin);

        var solapadas = reservaRepository.findReservasSuperpuestas(
                req.getEspacioId(), inicio, fin
        );

        if (!solapadas.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El espacio ya está reservado en ese horario");
        }
        String patenteNormalizada = req.getPatente() == null ? null : req.getPatente().trim().toUpperCase();
        if (patenteNormalizada != null && !patenteNormalizada.isBlank()) {
            var solapadasPatente = reservaRepository.findReservasPorPatenteSuperpuestas(
                    patenteNormalizada, inicio, fin
            );
            if (!solapadasPatente.isEmpty()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Ya existe una reserva activa para esa patente en ese horario"
                );
            }
        }
        Reserva r = new Reserva();
        r.setUsuarioId(req.getUsuarioId());
        r.setEspacio(espacio);
        r.setTipoVehiculo(tipoVehiculo);
        r.setFechaInicio(inicio);
        r.setFechaFin(fin);
        r.setEstado(Reserva.EstadoReserva.ACTIVA);

        String patente = req.getPatente();
        r.setPatente(patente == null || patente.isBlank()
                ? "SIN-PATENTE"
                : patente.trim().toUpperCase());

        Reserva saved = reservaRepository.saveAndFlush(r);

        if (espacio.getEstado() == Espacio.EstadoEspacio.LIBRE) {
            espacio.setEstado(Espacio.EstadoEspacio.RESERVADO);
            espacioRepository.save(espacio);
        }

        try {
            reservaNotificationService.sendConfirmacion(saved);
        } catch (Exception e) {
            System.err.println("⚠ No se pudo enviar notificación: " + e.getMessage());
        }
        notificacionInAppService.crear(
                saved.getUsuarioId(),
                "CLIENTE",
                "Tu reserva fue creada correctamente."
        );

        return saved;
    }

    // ============================================================
    // =                   OBTENER / LISTAR / CANCELAR            =
    // ============================================================
    @Override
    public Reserva obtenerReserva(Long id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva no encontrada"));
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
        return reservaRepository.saveAndFlush(r);
    }

    // ============================================================
    // =               CALCULAR PRECIO ESTIMADO                   =
    // ============================================================
    @Override
    public Double calcularPrecioEstimado(Long tipoVehiculoId, LocalDateTime inicio, LocalDateTime fin) {
        if (inicio == null || fin == null || tipoVehiculoId == null)
            throw new IllegalArgumentException("Parámetros inválidos");

        long minutos = Duration.between(inicio, fin).toMinutes();
        if (minutos <= 0) return 0.0;

        long horasCompletas = Math.max(1, (minutos + 59) / 60);

        TipoVehiculo tipoVehiculo = tipoVehiculoRepository.findById(tipoVehiculoId)
                .orElseThrow(() -> new RuntimeException("Tipo vehículo no encontrado"));

        Tarifa tarifa = tarifaRepository.findVigenteByTipoVehiculo(tipoVehiculo, inicio)
                .orElseThrow(() -> new RuntimeException("No hay tarifa vigente"));

        BigDecimal monto = tarifa.getMontoPorHora().multiply(BigDecimal.valueOf(horasCompletas));
        return monto.doubleValue();
    }

    // ============================================================
    // =                MODIFICAR RESERVA                          =
    // ============================================================
    @Override
    @Transactional
    public ReservaDTO modificarReserva(Long id, CrearReservaRequest request) {

        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));

        LocalDateTime ahora = LocalDateTime.now(ZoneId.of("America/Argentina/Buenos_Aires"));
        if (request.getFechaInicio().isBefore(ahora)) {
            throw new RuntimeException("La fecha de inicio no puede ser en el pasado");
        }

        if (!request.getFechaFin().isAfter(request.getFechaInicio())) {
            throw new RuntimeException("La fecha fin debe ser posterior a inicio");
        }

        boolean solapada = !reservaRepository.findSolapadasExcluyendo(
                id,
                request.getEspacioId(),
                request.getFechaInicio(),
                request.getFechaFin()
        ).isEmpty();

        if (solapada) {
            throw new RuntimeException("El horario solicitado se superpone con otra reserva en el mismo espacio");
        }

        String patenteNorm = request.getPatente() == null ? null : request.getPatente().trim().toUpperCase();
        if (patenteNorm != null && !patenteNorm.isBlank()) {
            boolean solapadaPatente = !reservaRepository.findSolapadasPorPatenteExcluyendo(
                    id,
                    patenteNorm,
                    request.getFechaInicio(),
                    request.getFechaFin()
            ).isEmpty();

            if (solapadaPatente) {
                throw new RuntimeException("La patente ya tiene una reserva activa en ese horario");
            }
        }


        Espacio espacio = espacioRepository.findById(request.getEspacioId())
                .orElseThrow(() -> new RuntimeException("Espacio no encontrado"));

        TipoVehiculo tipoVehiculo = tipoVehiculoRepository.findById(request.getTipoVehiculoId())
                .orElseThrow(() -> new RuntimeException("Tipo vehículo no encontrado"));

        reserva.setFechaInicio(request.getFechaInicio());
        reserva.setFechaFin(request.getFechaFin());
        reserva.setTipoVehiculo(tipoVehiculo);
        reserva.setEspacio(espacio);
        reserva.setUsuarioId(request.getUsuarioId());
        reserva.setPatente(
                request.getPatente() == null || request.getPatente().isBlank()
                        ? "SIN-PATENTE"
                        : request.getPatente().trim().toUpperCase()
        );

        Reserva guardada = reservaRepository.save(reserva);

        ReservaDTO dto = new ReservaDTO();
        dto.setId(guardada.getId());
        dto.setUsuarioId(guardada.getUsuarioId());
        dto.setEspacioId(guardada.getEspacio().getId());
        dto.setTipoVehiculoId(guardada.getTipoVehiculo().getId());
        dto.setEstado(guardada.getEstado().name());
        dto.setPatente(guardada.getPatente());
        dto.setFechaInicio(guardada.getFechaInicio());
        dto.setFechaFin(guardada.getFechaFin());
        notificacionInAppService.crear(
                guardada.getUsuarioId(),
                "CLIENTE",
                "Tu reserva fue actualizada correctamente."
        );


        return dto;
    }

    // ============================================================
    // =             DISPONIBILIDAD EXCLUYENDO RESERVA            =
    // ============================================================
    @Override
    public boolean estaDisponible(Long espacioId, LocalDateTime inicio, LocalDateTime fin) {

        var solapadas = reservaRepository.findReservasSuperpuestas(
                espacioId, inicio, fin
        );

        return solapadas.isEmpty();
    }

    @Override
    public boolean estaDisponibleExcluyendo(Long reservaId, Long espacioId, LocalDateTime inicio, LocalDateTime fin) {

        var solapadas = reservaRepository.findSolapadasExcluyendo(
                reservaId, espacioId, inicio, fin
        );

        return solapadas.isEmpty();
    }

    // ============================================================
    // =                      UTILIDAD                             =
    // ============================================================
    private LocalDateTime redondearALaSiguienteMediaHora(LocalDateTime dt) {
        int minuto = dt.getMinute();

        if (minuto <= 0) return dt.withSecond(0).withNano(0);
        if (minuto <= 30) return dt.withMinute(30).withSecond(0).withNano(0);

        return dt.plusHours(1).withMinute(0).withSecond(0).withNano(0);
    }
}
