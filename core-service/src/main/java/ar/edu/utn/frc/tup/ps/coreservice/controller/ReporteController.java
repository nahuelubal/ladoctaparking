package ar.edu.utn.frc.tup.ps.coreservice.controller;
import ar.edu.utn.frc.tup.ps.coreservice.dto.IngresosAnualesResponse;
import ar.edu.utn.frc.tup.ps.coreservice.dto.IngresosMensualesResponse;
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

    // ==========================================================
    //             📌 OCUPACIÓN ACTUAL + DIARIA
    // ==========================================================
    @GetMapping("/ocupacion")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLEADO')")
    public ResponseEntity<OcupacionDTO> getOcupacion(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to
    ) {
        return ResponseEntity.ok(
                reporteService.getOcupacionActualYDiaria(from, to)
        );
    }

    // ==========================================================
    //                   📌 INGRESOS DIARIOS
    // ==========================================================
    @GetMapping("/ingresos/diarios")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLEADO')")
    public ResponseEntity<IngresosResumenDTO> getIngresos(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime from,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime to
    ) {
        return ResponseEntity.ok(
                reporteService.getIngresos(from, to)
        );
    }

    // ==========================================================
    //                     📌 ABONOS POR ESTADO
    // ==========================================================
    @GetMapping("/abonos")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLEADO')")
    public ResponseEntity<AbonoEstadoDTO> getAbonosPorEstado(
            @RequestParam(defaultValue = "VENCIDO") String estado,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to
    ) {
        return ResponseEntity.ok(
                reporteService.getAbonosPorEstado(estado, from, to)
        );
    }

    // ==========================================================
    //                 📌 OCUPACIÓN POR FRANJA HORARIA
    // ==========================================================
    @GetMapping("/ocupacion/franja")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLEADO')")
    public ResponseEntity<List<FranjaHorariaDTO>> getOcupacionPorFranja(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime from,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime to,

            @RequestParam(defaultValue = "HOUR") String bucket
    ) {
        return ResponseEntity.ok(
                reporteService.getOcupacionPorFranja(from, to, bucket)
        );
    }

    // ==========================================================
    //                   📌 INGRESOS MENSUALES
    // ==========================================================
    @GetMapping("/ingresos/mensuales")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLEADO')")
    public ResponseEntity<IngresosMensualesResponse> getIngresosMensuales(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to
    ) {
        return ResponseEntity.ok(
                reporteService.getIngresosMensuales(from, to)
        );
    }

    // ==========================================================
    //                     📌 INGRESOS ANUALES
    // ==========================================================
    @GetMapping("/ingresos/anuales")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLEADO')")
    public ResponseEntity<IngresosAnualesResponse> getIngresosAnuales(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to
    ) {
        return ResponseEntity.ok(
                reporteService.getIngresosAnuales(from, to)
        );
    }
}
