package ar.edu.utn.frc.tup.ps.coreservice.controller;

import ar.edu.utn.frc.tup.ps.coreservice.dto.NotificacionInAppDTO;
import ar.edu.utn.frc.tup.ps.coreservice.services.NotificacionInAppService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notificaciones/inapp")
@RequiredArgsConstructor
public class NotificacionInAppController {

    private final NotificacionInAppService service;

    @GetMapping("/user/{usuarioId}")
    public ResponseEntity<List<NotificacionInAppDTO>> getByUsuario(
            @PathVariable Long usuarioId,
            @RequestParam String rol
    ) {
        return ResponseEntity.ok(service.getByUsuario(usuarioId, rol));
    }

    @PostMapping("/{id}/leer")
    public ResponseEntity<Void> marcarLeida(@PathVariable Long id) {
        service.marcarLeida(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/user/{usuarioId}/leer-todas")
    public ResponseEntity<Void> marcarTodas(
            @PathVariable Long usuarioId,
            @RequestParam String rol
    ) {
        service.marcarTodas(usuarioId, rol);
        return ResponseEntity.ok().build();
    }
}

