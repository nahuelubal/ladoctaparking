package ar.edu.utn.frc.tup.ps.coreservice.services;

import ar.edu.utn.frc.tup.ps.coreservice.dto.IngresosAnualesResponse;
import ar.edu.utn.frc.tup.ps.coreservice.dto.IngresosMensualesResponse;
import ar.edu.utn.frc.tup.ps.coreservice.dto.reportes.AbonoEstadoDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.reportes.FranjaHorariaDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.reportes.IngresosResumenDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.reportes.OcupacionDTO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface ReporteService {

    /**
     * Reporte de ocupación actual y promedio diario.
     */
    OcupacionDTO getOcupacionActualYDiaria(LocalDate from, LocalDate to);

    /**
     * Reporte de ingresos entre fechas, agrupado por día.
     */
    IngresosResumenDTO getIngresos(LocalDateTime from, LocalDateTime to);

    /**
     * Reporte de abonos según su estado.
     */
    AbonoEstadoDTO getAbonosPorEstado(String estado, LocalDate from, LocalDate to);

    /**
     * Reporte de ocupación promedio y máxima por franja horaria.
     */
    List<FranjaHorariaDTO> getOcupacionPorFranja(LocalDateTime from, LocalDateTime to, String bucket);
    IngresosMensualesResponse getIngresosMensuales(LocalDate from, LocalDate to);

    IngresosAnualesResponse getIngresosAnuales(LocalDate from, LocalDate to);

}
