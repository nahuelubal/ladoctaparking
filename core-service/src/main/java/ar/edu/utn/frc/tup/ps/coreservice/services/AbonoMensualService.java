package ar.edu.utn.frc.tup.ps.coreservice.services;
import ar.edu.utn.frc.tup.ps.coreservice.dto.AbonoMensualDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.CrearAbonoRequest;
import ar.edu.utn.frc.tup.ps.coreservice.entities.AbonoMensual;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AbonoMensualService {

    AbonoMensualDTO crearAbono(CrearAbonoRequest req);

    AbonoMensualDTO obtener(Long id);
    List<AbonoMensualDTO> listarTodos(Long idUsuario);
    List<AbonoMensualDTO> listarPorUsuarioYEstado(Long usuarioId, AbonoMensual.EstadoAbono estado);

    Page<AbonoMensualDTO> listar(Long usuarioId, AbonoMensual.EstadoAbono estado, Pageable pageable);

    AbonoMensualDTO cancelarAbono(Long id);

    AbonoMensualDTO renovarAbono(Long id);

    /** Marca ACTIVO con fecha_fin < hoy como VENCIDO. Devuelve cantidad afectada. */
    int marcarVencidos();
}
