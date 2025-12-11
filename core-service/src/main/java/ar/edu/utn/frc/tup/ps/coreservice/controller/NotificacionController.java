package ar.edu.utn.frc.tup.ps.coreservice.controller;
import ar.edu.utn.frc.tup.ps.coreservice.dto.NotificacionCreateDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.NotificacionDTO;
import ar.edu.utn.frc.tup.ps.coreservice.services.NotificacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notificaciones")
@RequiredArgsConstructor
public class NotificacionController {

    private final NotificacionService service;

    @PostMapping
    public ResponseEntity<NotificacionDTO> crear(@RequestBody NotificacionCreateDTO dto) {
        return ResponseEntity.ok(service.crear(dto));
    }

    @GetMapping
    public ResponseEntity<?> listar(
            @RequestParam(required = false) String destinatario,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) String estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(service.listar(destinatario, tipo, estado, PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificacionDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtener(id));
    }

    @PostMapping("/{id}/reenviar")
    public ResponseEntity<Void> reenviar(@PathVariable Long id) {
        service.reenviar(id);
        return ResponseEntity.noContent().build();
    }
}
