package ar.edu.utn.frc.tup.ps.coreservice.controller;

import ar.edu.utn.frc.tup.ps.coreservice.dto.CrearReservaRequest;
import ar.edu.utn.frc.tup.ps.coreservice.dto.ReservaDTO;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Reserva;
import ar.edu.utn.frc.tup.ps.coreservice.services.ReservaService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/v1/reservas")
@RequiredArgsConstructor
public class ReservaController {

    private final ReservaService reservaService;
    private final ModelMapper mapper;

    private ReservaDTO toDto(Reserva r) {
        return mapper.map(r, ReservaDTO.class);
    }

    @PostMapping
    public ResponseEntity<ReservaDTO> crear(@RequestBody CrearReservaRequest request) {
        Reserva r = reservaService.crearReserva(request);
        return ResponseEntity.ok(toDto(r));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservaDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(toDto(reservaService.obtenerReserva(id)));
    }

    @GetMapping
    public ResponseEntity<List<ReservaDTO>> listar(@RequestParam(required = false) Long usuarioId) {
        List<ReservaDTO> list = reservaService.listarReservas(usuarioId).stream()
                .map(this::toDto).toList();
        return ResponseEntity.ok(list);
    }

    @PutMapping("/{id}/cancelar")
    public ResponseEntity<ReservaDTO> cancelar(@PathVariable Long id) {
        Reserva r = reservaService.cancelarReserva(id);
        return ResponseEntity.ok(toDto(r));
    }
}
