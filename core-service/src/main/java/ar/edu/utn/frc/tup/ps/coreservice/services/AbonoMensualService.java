package ar.edu.utn.frc.tup.ps.coreservice.services;
import ar.edu.utn.frc.tup.ps.coreservice.dto.CrearAbonoRequest;
import ar.edu.utn.frc.tup.ps.coreservice.entities.AbonoMensual;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AbonoMensualService {

    AbonoMensual crearAbono(CrearAbonoRequest req);

    AbonoMensual obtener(Long id);
    List<AbonoMensual> listarTodos();

    Page<AbonoMensual> listar(Long usuarioId, AbonoMensual.EstadoAbono estado, Pageable pageable);

    AbonoMensual cancelarAbono(Long id);

    AbonoMensual renovarAbono(Long id, int dias);

    /** Marca ACTIVO con fecha_fin < hoy como VENCIDO. Devuelve cantidad afectada. */
    int marcarVencidos();
}
