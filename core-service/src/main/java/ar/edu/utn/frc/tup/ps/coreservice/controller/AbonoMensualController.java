package ar.edu.utn.frc.tup.ps.coreservice.controller;

import ar.edu.utn.frc.tup.ps.coreservice.dto.AbonoMensualDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.CrearAbonoRequest;
import ar.edu.utn.frc.tup.ps.coreservice.entities.AbonoMensual;
import ar.edu.utn.frc.tup.ps.coreservice.services.AbonoMensualService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/v1/abonos")
@RequiredArgsConstructor
public class AbonoMensualController {

    private final AbonoMensualService service;
    private final ModelMapper mapper;

    private AbonoMensualDTO toDto(AbonoMensual e) {
        return mapper.map(e, AbonoMensualDTO.class);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AbonoMensualDTO> obtener(@PathVariable Long id) {
        AbonoMensual entity = service.obtener(id);
        return ResponseEntity.ok(toDto(entity));
    }

    @GetMapping
    public ResponseEntity<Page<AbonoMensualDTO>> listar(
            @RequestParam(required = false) Long usuarioId,
            @RequestParam(required = false) AbonoMensual.EstadoAbono estado,
            Pageable pageable) {

        Page<AbonoMensual> page = service.listar(usuarioId, estado, pageable);
        Page<AbonoMensualDTO> dtoPage = page.map(this::toDto);
        return ResponseEntity.ok(dtoPage);
    }

    @GetMapping("/todos")
    public ResponseEntity<List<AbonoMensualDTO>> listarTodos() {
        List<AbonoMensualDTO> list = service.listarTodos().stream().map(this::toDto).toList();
        return ResponseEntity.ok(list);
    }

    @PostMapping("/crear")
    public ResponseEntity<AbonoMensualDTO> crear(@Valid @RequestBody CrearAbonoRequest req) {
        AbonoMensual creado = service.crearAbono(req);
        return ResponseEntity.ok(toDto(creado));
    }

    @PutMapping("/cancelar/{id}")
    public ResponseEntity<AbonoMensualDTO> cancelar(@PathVariable Long id) {
        AbonoMensual cancelado = service.cancelarAbono(id);
        return ResponseEntity.ok(toDto(cancelado));
    }

    @PutMapping("/renovar/{id}")
    public ResponseEntity<AbonoMensualDTO> renovar(
            @PathVariable Long id,
            @RequestParam(defaultValue = "30") int dias) {
        AbonoMensual renovado = service.renovarAbono(id, dias);
        return ResponseEntity.ok(toDto(renovado));
    }
}
