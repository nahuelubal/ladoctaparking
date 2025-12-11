package ar.edu.utn.frc.tup.ps.coreservice.services.impl;

import ar.edu.utn.frc.tup.ps.coreservice.dto.AbonoMensualDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.CrearAbonoRequest;
import ar.edu.utn.frc.tup.ps.coreservice.dto.NotificacionCreateDTO;
import ar.edu.utn.frc.tup.ps.coreservice.entities.*;
import ar.edu.utn.frc.tup.ps.coreservice.entities.AbonoMensual.EstadoAbono;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.*;
import ar.edu.utn.frc.tup.ps.coreservice.services.*;
import ar.edu.utn.frc.tup.ps.coreservice.utils.EmailTemplateUtil;
import com.beust.ah.A;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AbonoMensualServiceImpl implements AbonoMensualService {

    private final AbonoMensualRepository abonoRepository;
    private final EspacioRepository espacioRepository;
    private final TipoVehiculoRepository tipoVehiculoRepository;
    private final TarifaRepository tarifaRepository;
    private final PagoRepository pagoRepository;
    private final MetodoPagoRepository metodoPagoRepository;
    private final UserServiceClient userServiceClient;
    private final NotificacionService notificacionService;
    private final AuthService authService;
    private final NotificacionInAppService notificacionInAppService;

    @Override
    @Transactional
    public AbonoMensualDTO crearAbono(CrearAbonoRequest req) {

        Long usuarioId = authService.getAuthenticatedUserId();

        var usuario = userServiceClient.obtenerUsuarioPorId(usuarioId);
        if (usuario == null) {
            throw new EntityNotFoundException("Usuario no encontrado en User-Service");
        }

        LocalDate hoy = LocalDate.now();
        LocalDate inicio = (req.getFechaInicio() != null) ? req.getFechaInicio() : hoy;
        LocalDate fin = inicio.plusMonths(1);

        if (inicio.isBefore(hoy)) {
            throw new IllegalArgumentException("La fecha de inicio del abono no puede ser anterior a hoy");
        }

        req.setFechaInicio(inicio);

        TipoVehiculo tipoVehiculo = tipoVehiculoRepository.findById(req.getTipoVehiculoId())
                .orElseThrow(() -> new EntityNotFoundException("Tipo de vehículo no encontrado"));

        Tarifa tarifa = tarifaRepository.findById(req.getTarifaId())
                .orElseThrow(() -> new EntityNotFoundException("Tarifa no encontrada"));

        boolean existeActivo = abonoRepository.existsByPatenteAndEstado(req.getPatente(), EstadoAbono.ACTIVO);
        if (existeActivo) {
            throw new IllegalStateException("Ya existe un abono activo para esta patente");
        }

        Espacio espacio = espacioRepository.findFirstByTipoVehiculoAndEstado(
                tipoVehiculo,
                Espacio.EstadoEspacio.LIBRE
        ).orElseThrow(() ->
                new IllegalStateException("No hay espacios disponibles para este tipo de vehículo")
        );

        // ---------------------------------------
        // Crear ABONO
        // ---------------------------------------
        AbonoMensual abono = new AbonoMensual();
        abono.setUsuarioId(usuarioId);
        abono.setEspacio(espacio);
        abono.setTipoVehiculo(tipoVehiculo);
        abono.setTarifa(tarifa);
        abono.setPatente(req.getPatente());
        abono.setFechaInicio(inicio);
        abono.setFechaFin(fin);
        abono.setEstado(EstadoAbono.ACTIVO);

        AbonoMensual guardado = abonoRepository.save(abono);

        // ---------------------------------------
        // Construir HTML del email (plantilla linda)
        // ---------------------------------------
        String contenido = """
                <div style="margin: 15px 0; padding: 15px; background:#f5f9ff; border-radius: 8px;">
                    <p><b>📅 Inicio:</b> %s</p>
                    <p><b>📅 Fin:</b> %s</p>
                    <p><b>🚗 Tipo vehículo:</b> %s</p>
                    <p><b>💰 Monto mensual:</b> $%s</p>
                    <p><b>🅿 Espacio asignado:</b> %s</p>
                </div>
                """.formatted(
                inicio,
                fin,
                tipoVehiculo.getNombre(),
                tarifa.getMontoMensual(),
                espacio.getCodigo()
        );

        String html = EmailTemplateUtil.plantillaLaDocta(
                "🚗 Abono mensual activado",
                "Tu abono mensual fue activado correctamente.",
                contenido
        );

        // ---------------------------------------
        // Registrar NOTIFICACIÓN (envía mail)
        // ---------------------------------------
        notificacionService.crear(
                NotificacionCreateDTO.builder()
                        .destinatario(usuario.getEmail())
                        .asunto("✔️ Abono mensual activado - LaDoctaParking")
                        .cuerpo(html)
                        .tipo("ABONO_ACTIVACION")   // <-- ahora es coherente
                        .usuarioId(usuarioId)
                        .enviarAhora(true)
                        .build()
        );

        // ---------------------------------------
        // Ocupa el espacio
        // ---------------------------------------
        espacio.setEstado(Espacio.EstadoEspacio.OCUPADO);
        espacioRepository.save(espacio);
        notificacionInAppService.crear(usuarioId, "CLIENTE",
                "Tu abono mensual ha sido creado correctamente.");


        return mapToDto(guardado);
    }



    // ------------------ resto de los métodos se mantienen igual ---------------------

    @Override
    @Transactional(readOnly = true)
    public AbonoMensualDTO obtener(Long id) {
        AbonoMensual abonoMensual = abonoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Abono no encontrado"));
        return mapToDto(abonoMensual);
    }

    @Override
    public List<AbonoMensualDTO> listarTodos(Long idUsuario) {
        return abonoRepository.findByUsuarioId(idUsuario, Sort.by(Sort.Direction.DESC, "fechaFin"))
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<AbonoMensualDTO> listarPorUsuarioYEstado(Long usuarioId, EstadoAbono estado) {
        return abonoRepository.findByUsuarioIdAndEstado(usuarioId, estado, Sort.by(Sort.Direction.DESC, "fechaFin"))
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AbonoMensualDTO> listar(Long usuarioId, EstadoAbono estado, Pageable pageable) {
        Page<AbonoMensual> page;
        if (usuarioId != null && estado != null) {
            AbonoMensual probe = new AbonoMensual();
            probe.setUsuarioId(usuarioId);
            probe.setEstado(estado);
            ExampleMatcher matcher = ExampleMatcher.matchingAll();
            page = abonoRepository.findAll(Example.of(probe, matcher), pageable);
        } else if (usuarioId != null) {
            page = abonoRepository.findByUsuarioId(usuarioId, pageable);
        } else if (estado != null) {
            page = abonoRepository.findByEstado(estado, pageable);
        } else {
            page = abonoRepository.findAll(pageable);
        }

        return page.map(this::mapToDto);
    }

    @Override
    @Transactional
    public AbonoMensualDTO cancelarAbono(Long id) {
        AbonoMensual abono = abonoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Abono no encontrado"));

        if (abono.getEstado() == EstadoAbono.CANCELADO) {
            return mapToDto(abono);
        }

        boolean tienePagoConfirmado =
                pagoRepository.existsByAbono_IdAndEstado(abono.getId(), EstadoPago.COMPLETADO);

        if (tienePagoConfirmado) {
            throw new IllegalStateException("No se puede cancelar un abono que ya fue pagado.");
        }

        LocalDate hoy = LocalDate.now();
        LocalDate inicio = abono.getFechaInicio();

        LocalDate limiteCancelacion = inicio.plusDays(5);

        if (!hoy.isBefore(limiteCancelacion)) {
            throw new IllegalStateException(
                    "Solo puedes cancelar el abono dentro de los primeros 5 días desde su inicio."
            );
        }

        abono.setEstado(EstadoAbono.CANCELADO);
        abonoRepository.save(abono);

        Espacio espacio = abono.getEspacio();
        if (espacio != null) {
            espacio.setEstado(Espacio.EstadoEspacio.LIBRE);
            espacioRepository.save(espacio);
        }

        return mapToDto(abono);
    }

    @Override
    @Transactional
    public AbonoMensualDTO renovarAbono(Long id) {
        AbonoMensual abono = abonoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Abono no encontrado"));

        if (abono.getEstado() == EstadoAbono.CANCELADO) {
            throw new IllegalStateException("No se puede renovar un abono cancelado.");
        }

        LocalDate hoy = LocalDate.now();
        LocalDate fechaFinActual = abono.getFechaFin();

        boolean vencido = fechaFinActual.isBefore(hoy);
        boolean cercaDeVencimiento = !vencido && !fechaFinActual.isAfter(hoy.plusDays(7));

        if (!vencido && !cercaDeVencimiento) {
            throw new IllegalStateException(
                    "Solo se puede renovar si el abono está vencido o próximo a vencer (hasta 7 días antes)."
            );
        }

        LocalDate nuevaFechaFin = fechaFinActual.plusMonths(1);

        abono.setFechaFin(nuevaFechaFin);
        abono.setEstado(EstadoAbono.ACTIVO);

        AbonoMensual renovado = abonoRepository.save(abono);
        return mapToDto(renovado);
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

    private AbonoMensualDTO mapToDto(AbonoMensual abono) {
        AbonoMensualDTO dto = new AbonoMensualDTO();
        dto.setId(abono.getId());
        dto.setUsuarioId(abono.getUsuarioId());
        dto.setEspacioId(abono.getEspacio() != null ? abono.getEspacio().getId() : null);
        dto.setTipoVehiculoId(abono.getTipoVehiculo() != null ? abono.getTipoVehiculo().getId() : null);
        dto.setTarifaId(abono.getTarifa() != null ? abono.getTarifa().getId() : null);
        dto.setPatente(abono.getPatente());
        dto.setFechaInicio(abono.getFechaInicio());
        dto.setFechaFin(abono.getFechaFin());
        dto.setEstado(abono.getEstado() != null ? abono.getEstado().name() : null);
        dto.setEspacio(
                abono.getEspacio() != null ? abono.getEspacio().getCodigo() : null
        );
        dto.setMontoMensual(
                abono.getTarifa() != null ? abono.getTarifa().getMontoMensual() : null
        );

        Pago pago = pagoRepository.findTopByAbono_IdOrderByFechaPagoDesc(abono.getId());
        boolean pagado = pago != null && pago.getEstado() == EstadoPago.COMPLETADO;
        dto.setPagado(pagado);

        return dto;
    }
}
