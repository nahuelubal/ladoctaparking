package ar.edu.utn.frc.tup.ps.coreservice.controller;

import ar.edu.utn.frc.tup.ps.coreservice.dto.CrearAbonoRequest;
import ar.edu.utn.frc.tup.ps.coreservice.entities.AbonoMensual;
import ar.edu.utn.frc.tup.ps.coreservice.services.AbonoMensualService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/abonos")
@RequiredArgsConstructor
public class AbonoMensualController {

    private final AbonoMensualService service;

    // GET /api/v1/abonos?usuarioId=&estado=&page=&size=
    @GetMapping("/getPage")
    public Page<AbonoMensual> listar(
            @RequestParam(required = false) Long usuarioId,
            @RequestParam(required = false) AbonoMensual.EstadoAbono estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("fechaFin").descending());
        return service.listar(usuarioId, estado, pageable);
    }
    @GetMapping("/listar")
    public ResponseEntity<List<AbonoMensual>> listarTodos() {
        return ResponseEntity.ok(service.listarTodos());
    }

    // GET /api/v1/abonos/{id}
    @GetMapping("/obtener/{id}")
    public AbonoMensual obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    // POST /api/v1/abonos
    @PostMapping("/crear")
    public ResponseEntity<AbonoMensual> crear(@Valid @RequestBody CrearAbonoRequest req) {
        return ResponseEntity.ok(service.crearAbono(req));
    }

    // PUT /api/v1/abonos/{id}/cancelar
    @PutMapping("/cancelar/{id}")
    public ResponseEntity<AbonoMensual> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(service.cancelarAbono(id));
    }

    // PUT /api/v1/abonos/{id}/renovar?dias=30  (opcional, default 30)
    @PutMapping("/renovar/{id}")
    public ResponseEntity<AbonoMensual> renovar(
            @PathVariable Long id,
            @RequestParam(defaultValue = "30") int dias) {
        return ResponseEntity.ok(service.renovarAbono(id, dias));
    }
}
