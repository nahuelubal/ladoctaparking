package ar.edu.utn.frc.tup.ps.coreservice.controller;
import ar.edu.utn.frc.tup.ps.coreservice.dto.reportes.*;
import ar.edu.utn.frc.tup.ps.coreservice.services.ReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;

    // ======================= OCUPACIÓN ===========================
    @GetMapping("/ocupacion")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLEADO')")
    public ResponseEntity<OcupacionDTO> getOcupacion(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        OcupacionDTO dto = reporteService.getOcupacionActualYDiaria(from, to);
        return ResponseEntity.ok(dto);
    }

    // ======================= INGRESOS ===========================
    @GetMapping("/ingresos")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLEADO')")
    public ResponseEntity<IngresosResumenDTO> getIngresos(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to
    ) {
        IngresosResumenDTO dto = reporteService.getIngresos(from, to);
        return ResponseEntity.ok(dto);
    }

    // ======================= ABONOS ===========================
    @GetMapping("/abonos")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLEADO')")
    public ResponseEntity<AbonoEstadoDTO> getAbonosPorEstado(
            @RequestParam(defaultValue = "VENCIDO") String estado,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        AbonoEstadoDTO dto = reporteService.getAbonosPorEstado(estado, from, to);
        return ResponseEntity.ok(dto);
    }

    // ======================= OCUPACIÓN POR FRANJA ===========================
    @GetMapping("/ocupacion/franja")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLEADO')")
    public ResponseEntity<List<FranjaHorariaDTO>> getOcupacionPorFranja(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "HOUR") String bucket
    ) {
        List<FranjaHorariaDTO> result = reporteService.getOcupacionPorFranja(from, to, bucket);
        return ResponseEntity.ok(result);
    }
}
