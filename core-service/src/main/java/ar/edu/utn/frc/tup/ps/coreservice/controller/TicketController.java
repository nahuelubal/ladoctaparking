package ar.edu.utn.frc.tup.ps.coreservice.controller;

import ar.edu.utn.frc.tup.ps.coreservice.dtos.TicketCreateDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dtos.TicketEntradaDto;
import ar.edu.utn.frc.tup.ps.coreservice.dtos.TipoVehiculoDTO;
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
    public ResponseEntity<TicketEntradaDto> registrarEntrada(@RequestBody TicketCreateDTO dto) {
        return ResponseEntity.ok(ticketService.registrarEntrada(dto));
    }

    @PostMapping("/salida/{id}")
    public ResponseEntity<TicketEntradaDto> registrarSalida(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.registrarSalida(id));
    }

    @GetMapping("/activos")
    public ResponseEntity<List<TicketEntradaDto>> listarActivos() {
        return ResponseEntity.ok(ticketService.listarTicketsActivos());
    }

    @GetMapping("/{codigo}")
    public ResponseEntity<TicketEntradaDto> buscarPorCodigo(@PathVariable String codigo) {
        return ticketService.buscarPorCodigo(codigo)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/historial")
    public ResponseEntity<List<TicketEntradaDto>> historial() {
        return ResponseEntity.ok(ticketService.historialTickets());
    }

    @GetMapping("/tipos-vehiculos")
    public ResponseEntity<List<TipoVehiculoDTO>> getAllTiposVehiculos() {
        return ResponseEntity.ok(ticketService.obtenerTiposVehiculos());
    }

    // 🔹 Nuevos endpoints

    @GetMapping("/patente/{patente}")
    public ResponseEntity<TicketEntradaDto> buscarPorPatente(@PathVariable String patente) {
        return ticketService.buscarPorPatente(patente)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<TicketEntradaDto> buscarPorId(@PathVariable Long id) {
        return ticketService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/filtrar/todos")
    public ResponseEntity<List<TicketEntradaDto>> filtrarTodos() {
        return ResponseEntity.ok(ticketService.filtrarTodos());
    }

    @GetMapping("/filtrar/activos")
    public ResponseEntity<List<TicketEntradaDto>> filtrarActivos() {
        return ResponseEntity.ok(ticketService.filtrarActivos());
    }

    @GetMapping("/filtrar/pagados")
    public ResponseEntity<List<TicketEntradaDto>> filtrarPagados() {
        return ResponseEntity.ok(ticketService.filtrarPagados());
    }

    @GetMapping("/filtrar/cancelados")
    public ResponseEntity<List<TicketEntradaDto>> filtrarCancelados() {
        return ResponseEntity.ok(ticketService.filtrarCancelados());
    }
}

