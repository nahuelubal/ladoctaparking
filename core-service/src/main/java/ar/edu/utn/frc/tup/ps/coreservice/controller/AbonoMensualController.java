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
    

    
        @GetMapping("/{id}")
        public ResponseEntity<AbonoMensualDTO> obtener(@PathVariable Long id) {
            AbonoMensualDTO entity = service.obtener(id);
            return ResponseEntity.ok(entity);
        }
    
        @GetMapping
        public ResponseEntity<Page<AbonoMensualDTO>> listar(
                @RequestParam(required = false) Long usuarioId,
                @RequestParam(required = false) AbonoMensual.EstadoAbono estado,
                Pageable pageable) {
    
            Page<AbonoMensualDTO> page = service.listar(usuarioId, estado, pageable);
            return ResponseEntity.ok(page);
        }
    
        @GetMapping("/todos/{usuarioId}")
        public ResponseEntity<List<AbonoMensualDTO>> listarTodos(@PathVariable Long usuarioId) {
            List<AbonoMensualDTO> list = service.listarTodos(usuarioId);
            return ResponseEntity.ok(list);
        }
        @GetMapping("/filtros/{usuarioId}/estado/{estado}")
        public ResponseEntity<List<AbonoMensualDTO>> listarPorUsuarioYEstado(
                @PathVariable Long usuarioId,
                @PathVariable AbonoMensual.EstadoAbono estado) {
            return ResponseEntity.ok(service.listarPorUsuarioYEstado(usuarioId, estado));
        }

        @PostMapping("/crear")
        public ResponseEntity<AbonoMensualDTO> crear(@Valid @RequestBody CrearAbonoRequest req) {
            AbonoMensualDTO creado = service.crearAbono(req);
            return ResponseEntity.ok(creado);
        }
    
        @PutMapping("/cancelar/{id}")
        public ResponseEntity<AbonoMensualDTO> cancelar(@PathVariable Long id) {
            AbonoMensualDTO cancelado = service.cancelarAbono(id);
            return ResponseEntity.ok(cancelado);
        }
    
        @PutMapping("/renovar/{id}")
        public ResponseEntity<AbonoMensualDTO> renovar(
                @PathVariable Long id) {
            AbonoMensualDTO renovado = service.renovarAbono(id);
            return ResponseEntity.ok(renovado);
        }
    }
