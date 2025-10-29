package ar.edu.utn.frc.tup.ps.coreservice.services.impl;

import ar.edu.utn.frc.tup.ps.coreservice.dto.CrearAbonoRequest;
import ar.edu.utn.frc.tup.ps.coreservice.entities.*;
import ar.edu.utn.frc.tup.ps.coreservice.entities.AbonoMensual.EstadoAbono;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.*;
import ar.edu.utn.frc.tup.ps.coreservice.services.AbonoMensualService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AbonoMensualServiceImpl implements AbonoMensualService {

    private final AbonoMensualRepository abonoRepository;
    private final EspacioRepository espacioRepository;
    private final TipoVehiculoRepository tipoVehiculoRepository;
    private final TarifaRepository tarifaRepository;
    private final PagoAbonoRepository pagoAbonoRepository;

    @Override
    @Transactional
    public AbonoMensual crearAbono(CrearAbonoRequest req) {
        Espacio espacio = espacioRepository.findById(req.getEspacioId())
                .orElseThrow(() -> new EntityNotFoundException("Espacio no encontrado"));
        TipoVehiculo tipoVehiculo = tipoVehiculoRepository.findById(req.getTipoVehiculoId())
                .orElseThrow(() -> new EntityNotFoundException("Tipo de vehículo no encontrado"));
        Tarifa tarifa = tarifaRepository.findById(req.getTarifaId())
                .orElseThrow(() -> new EntityNotFoundException("Tarifa no encontrada"));

        // Crear abono por 1 mes
        LocalDate inicio = LocalDate.now();
        LocalDate fin = inicio.plusMonths(1);

        AbonoMensual abono = new AbonoMensual();
        abono.setUsuarioId(req.getUsuarioId());
        abono.setEspacio(espacio);
        abono.setTipoVehiculo(tipoVehiculo);
        abono.setTarifa(tarifa);
        abono.setFechaInicio(inicio);
        abono.setFechaFin(fin);
        abono.setEstado(EstadoAbono.ACTIVO);

        AbonoMensual guardado = abonoRepository.save(abono);

        // Registrar pago si vino método (opcional)
        if (req.getMetodoPago() != null && !req.getMetodoPago().isBlank()) {
            var montoMensual = tarifa.getMontoMensual(); // BigDecimal esperado por tu entidad
            if (montoMensual == null) {
                throw new IllegalStateException("La tarifa no tiene montoMensual configurado");
            }
            PagoAbono pago = new PagoAbono();
            pago.setAbono(guardado);
            // Si tu PagoAbono usa Double:
            pago.setMonto(montoMensual.doubleValue());
            pago.setMetodoPago(req.getMetodoPago());
            pagoAbonoRepository.save(pago);
        }
        // Ocupa el espacio
        espacio.setEstado(Espacio.EstadoEspacio.OCUPADO);
        espacioRepository.save(espacio);

        return guardado;
    }

    @Override
    @Transactional(readOnly = true)
    public AbonoMensual obtener(Long id) {
        return abonoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Abono no encontrado"));
    }

    @Override
    public List<AbonoMensual> listarTodos() {
        return abonoRepository.findAll(Sort.by("fechaFin").descending()).stream().toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AbonoMensual> listar(Long usuarioId, EstadoAbono estado, Pageable pageable) {
        if (usuarioId != null && estado != null) {
            // Ejemplo con ExampleMatcher si querés ambos filtros
            AbonoMensual probe = new AbonoMensual();
            probe.setUsuarioId(usuarioId);
            probe.setEstado(estado);
            ExampleMatcher matcher = ExampleMatcher.matchingAll();
            return abonoRepository.findAll(Example.of(probe, matcher), pageable);
        } else if (usuarioId != null) {
            return abonoRepository.findByUsuarioId(usuarioId, pageable);
        } else if (estado != null) {
            return abonoRepository.findByEstado(estado, pageable);
        }
        return abonoRepository.findAll(pageable);
    }

    @Override
    @Transactional
    public AbonoMensual cancelarAbono(Long id) {
        AbonoMensual abono = obtener(id);
        if (abono.getEstado() == EstadoAbono.CANCELADO) return abono;

        abono.setEstado(EstadoAbono.CANCELADO);
        abonoRepository.save(abono);

        // Libera el espacio
        Espacio espacio = abono.getEspacio();
        if (espacio != null) {
            espacio.setEstado(Espacio.EstadoEspacio.LIBRE);
            espacioRepository.save(espacio);
        }

        return abono;
    }

    @Override
    @Transactional
    public AbonoMensual renovarAbono(Long id, int dias) {
        if (dias <= 0) dias = 30;
        AbonoMensual abono = obtener(id);

        // Extiende la fecha fin y reactiva si no estaba cancelado
        abono.setFechaFin(abono.getFechaFin().plusDays(dias));
        if (abono.getEstado() != EstadoAbono.CANCELADO) {
            abono.setEstado(EstadoAbono.ACTIVO);
        }

        return abonoRepository.save(abono);
    }

    @Override
    @Transactional
    public int marcarVencidos() {
        var hoy = LocalDate.now();
        var activosVencidos = abonoRepository.findByEstadoAndFechaFinBefore(EstadoAbono.ACTIVO, hoy);
        activosVencidos.forEach(a -> a.setEstado(EstadoAbono.VENCIDO));
        abonoRepository.saveAll(activosVencidos);
        return activosVencidos.size();
    }
}
