package ar.edu.utn.frc.tup.ps.coreservice.Controller;

import ar.edu.utn.frc.tup.ps.coreservice.Dtos.TicketCreateDTO;
import ar.edu.utn.frc.tup.ps.coreservice.Dtos.TicketDTO;
import ar.edu.utn.frc.tup.ps.coreservice.services.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @PostMapping("/entrada")
    public ResponseEntity<TicketDTO> registrarEntrada(@RequestBody TicketCreateDTO dto) {
        return ResponseEntity.ok(ticketService.registrarEntrada(dto));
    }

    @PostMapping("/salida/{id}")
    public ResponseEntity<TicketDTO> registrarSalida(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.registrarSalida(id));
    }

    @GetMapping("/activos")
    public ResponseEntity<List<TicketDTO>> listarActivos() {
        return ResponseEntity.ok(ticketService.listarTicketsActivos());
    }

    @GetMapping("/{codigo}")
    public ResponseEntity<TicketDTO> buscarPorCodigo(@PathVariable String codigo) {
        return ticketService.buscarPorCodigo(codigo)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/historial")
    public ResponseEntity<List<TicketDTO>> historial() {
        return ResponseEntity.ok(ticketService.historialTickets());
    }
}

