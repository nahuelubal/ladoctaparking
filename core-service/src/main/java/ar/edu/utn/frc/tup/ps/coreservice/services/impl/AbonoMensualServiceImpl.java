package ar.edu.utn.frc.tup.ps.coreservice.services.impl;

import ar.edu.utn.frc.tup.ps.coreservice.dto.AbonoMensualDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.CrearAbonoRequest;
import ar.edu.utn.frc.tup.ps.coreservice.dto.NotificacionCreateDTO;
import ar.edu.utn.frc.tup.ps.coreservice.entities.*;
import ar.edu.utn.frc.tup.ps.coreservice.entities.AbonoMensual.EstadoAbono;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.*;
import ar.edu.utn.frc.tup.ps.coreservice.services.AbonoMensualService;
import ar.edu.utn.frc.tup.ps.coreservice.services.AuthService;
import ar.edu.utn.frc.tup.ps.coreservice.services.EmailService;
import ar.edu.utn.frc.tup.ps.coreservice.services.NotificacionService;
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
    private final EmailService emailService;

    // ⭐ Nuevo servicio para obtener el usuario autenticado desde el header del Gateway
    private final AuthService authService;


    @Override
    @Transactional
    public AbonoMensualDTO crearAbono(CrearAbonoRequest req) {

        // ⭐ Obtener usuario autenticado desde el token (X-User-Id)
        Long usuarioId = authService.getAuthenticatedUserId();

        // ⭐ Buscar usuario REAL en user-service
        var usuario = userServiceClient.obtenerUsuarioPorId(usuarioId);
        if (usuario == null) {
            throw new EntityNotFoundException("Usuario no encontrado en User-Service");
        }

        // --------------------------------------------------------------
        // Validaciones de fecha
        // --------------------------------------------------------------
        LocalDate hoy = LocalDate.now();
        LocalDate inicio = req.getFechaInicio() != null ? req.getFechaInicio() : hoy;
        LocalDate fin = inicio.plusMonths(1);

        if (inicio.isBefore(hoy)) {
            throw new IllegalArgumentException("La fecha de inicio del abono no puede ser anterior a la fecha actual");
        }

        req.setFechaInicio(inicio);

        // --------------------------------------------------------------
        // Validaciones de modelos
        // --------------------------------------------------------------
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
                new IllegalStateException("No hay espacios disponibles para el tipo de vehículo: " + tipoVehiculo.getNombre())
        );

        // --------------------------------------------------------------
        // Crear y guardar abono
        // --------------------------------------------------------------
        AbonoMensual abono = new AbonoMensual();
        abono.setUsuarioId(usuarioId); // ⭐ ahora SIEMPRE viene del token
        abono.setEspacio(espacio);
        abono.setTipoVehiculo(tipoVehiculo);
        abono.setTarifa(tarifa);
        abono.setFechaInicio(inicio);
        abono.setFechaFin(fin);
        abono.setEstado(EstadoAbono.ACTIVO);
        abono.setPatente(req.getPatente());

        AbonoMensual guardado = abonoRepository.save(abono);


        // --------------------------------------------------------------
        // Enviar email y registrar notificación
        // --------------------------------------------------------------
        if (usuario.getEmail() != null) {

            String html = """
<table style="max-width: 580px; margin: auto; padding: 25px; 
              font-family: Arial, sans-serif; background-color: #ffffff; 
              border-radius: 12px; border: 1px solid #dce3eb;">
    <tr>
        <td style="text-align: center;">
            <h2 style="color:#1565c0; margin-bottom: 5px;">🚗 Abono mensual activado</h2>
            <p style="color:#555; font-size: 14px; margin-top: 0;">
                Gracias por confiar en LaDoctaParking
            </p>
            <hr style="border:none; border-top:1px solid #e5e5e5; margin: 20px 0;">
        </td>
    </tr>

    <tr>
        <td>
            <p>Hola <b>%s</b>,</p>
            <p>Tu abono mensual para la patente <b>%s</b> fue activado correctamente.</p>

            <div style="margin: 15px 0; padding: 15px; background:#f5f9ff; border-radius: 8px;">
                <p><b>📅 Inicio:</b> %s</p>
                <p><b>📅 Fin:</b> %s</p>
                <p><b>🚗 Tipo vehículo:</b> %s</p>
                <p><b>💰 Monto mensual:</b> $%s</p>
            </div>

            <p style="color:#555;">
                Recordá que podrás ver tus abonos activos desde el panel de usuario.
            </p>
        </td>
    </tr>

    <tr>
        <td style="text-align:center; padding-top: 30px;">
            <p style="font-size: 11px; color:#888;">
                Este mensaje fue enviado automáticamente. No respondas este correo.
            </p>
        </td>
    </tr>
</table>
""".formatted(
                    usuario.getNombre(),
                    guardado.getPatente(),
                    guardado.getFechaInicio(),
                    guardado.getFechaFin(),
                    tipoVehiculo.getNombre(),
                    tarifa.getMontoMensual()
            );

            // 💌 Enviar correo
            emailService.sendEmail(
                    usuario.getEmail(),
                    "✔️ Abono mensual activado - LaDoctaParking",
                    html
            );

            // 🔔 Registrar notificación
            notificacionService.crear(
                    NotificacionCreateDTO.builder()
                            .destinatario(usuario.getEmail())
                            .asunto("✔️ Abono mensual creado")
                            .cuerpo(html)
                            .tipo("ABONO_CREACION")
                            .usuarioId(usuarioId)
                            .enviarAhora(true)
                            .build()
            );
        }

        // --------------------------------------------------------------
        // Cambiar estado del espacio
        // --------------------------------------------------------------
        espacio.setEstado(Espacio.EstadoEspacio.OCUPADO);
        espacioRepository.save(espacio);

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

        if (abono.getEstado() == EstadoAbono.CANCELADO) return mapToDto(abono);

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

        abono.setFechaFin(abono.getFechaFin().plusMonths(1));
        if (abono.getEstado() != EstadoAbono.CANCELADO) {
            abono.setEstado(EstadoAbono.ACTIVO);
        }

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
        dto.setEspacio(abono.getEspacio().getCodigo() != null ? abono.getEspacio().getCodigo() : null);
        dto.setMontoMensual(abono.getTarifa().getMontoMensual() != null ? abono.getTarifa().getMontoMensual() : null);

        Pago pago = pagoRepository.findTopByAbono_IdOrderByFechaPagoDesc(abono.getId());
        boolean pagado = pago != null && pago.getEstado() == EstadoPago.COMPLETADO;
        dto.setPagado(pagado);

        return dto;
    }
}
