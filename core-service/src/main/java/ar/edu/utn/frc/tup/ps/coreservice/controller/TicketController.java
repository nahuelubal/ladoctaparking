package ar.edu.utn.frc.tup.ps.coreservice.controller;

import ar.edu.utn.frc.tup.ps.coreservice.dto.TicketCreateDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.TicketEntradaDto;
import ar.edu.utn.frc.tup.ps.coreservice.dto.TipoVehiculoDTO;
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

    // ENTRADA
    @PostMapping("/entrada")
    public ResponseEntity<TicketEntradaDto> registrarEntrada(@RequestBody TicketCreateDTO dto) {
        return ResponseEntity.ok(ticketService.registrarEntrada(dto));
    }

    // SALIDA (debe ser POST, no PUT)
    @PostMapping("/salida/{id}")
    public ResponseEntity<TicketEntradaDto> registrarSalida(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.registrarSalida(id));
    }

    // Buscar por código
    @GetMapping("/{codigo}")
    public ResponseEntity<?> buscarPorCodigo(@PathVariable String codigo) {
        return ticketService.buscarPorCodigo(codigo)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Buscar por patente
    @GetMapping("/patente/{patente}")
    public ResponseEntity<?> buscarPorPatente(@PathVariable String patente) {
        var resultados = ticketService.buscarPorPatente(patente);

        if (resultados.isEmpty()) {
            return ResponseEntity.notFound().build();
        }


        return ResponseEntity.ok(resultados.get(0));
    }


    // Buscar por ID
    @GetMapping("/id/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {
        return ticketService.buscarPorId(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // FILTROS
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

    // Tipos de vehículo
    @GetMapping("/tipos-vehiculos")
    public ResponseEntity<List<TipoVehiculoDTO>> getAllTiposVehiculos() {
        return ResponseEntity.ok(ticketService.obtenerTiposVehiculos());
    }
}
