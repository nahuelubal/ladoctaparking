package ar.edu.utn.frc.tup.ps.coreservice.controller;

import ar.edu.utn.frc.tup.ps.coreservice.dto.TicketCreateDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.TicketEntradaDto;
import ar.edu.utn.frc.tup.ps.coreservice.dto.TipoVehiculoDTO;
import ar.edu.utn.frc.tup.ps.coreservice.services.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;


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

    @GetMapping("/filtrar-todos")
    public ResponseEntity<List<TicketEntradaDto>> filtrarTodos() {
        return ResponseEntity.ok(ticketService.filtrarTodos());
    }

    @GetMapping("/codigo/{codigo}")
    public ResponseEntity<TicketEntradaDto> buscarPorCodigo(@PathVariable String codigo) {
        return ticketService.buscarPorCodigo(codigo)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }


    @GetMapping("/tipos-vehiculos")
    public ResponseEntity<List<TipoVehiculoDTO>> getAllTiposVehiculos() {
        return ResponseEntity.ok(ticketService.obtenerTiposVehiculos());
    }

    // 🔹 Nuevos endpoints

    @GetMapping("/patente/{patente}")
    public ResponseEntity<List<TicketEntradaDto>> buscarPorPatente(@PathVariable String patente) {
        List<TicketEntradaDto> resultados = ticketService.buscarPorPatente(patente);
        return resultados.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(resultados);
    }


    @GetMapping("/id/{id}")
    public ResponseEntity<TicketEntradaDto> buscarPorId(@PathVariable Long id) {
        return ticketService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }



    @GetMapping("/filtrar-activos")
    public ResponseEntity<List<TicketEntradaDto>> filtrarActivos() {
        return ResponseEntity.ok(ticketService.filtrarActivos());
    }

    @GetMapping("/filtrar-pagados")
    public ResponseEntity<List<TicketEntradaDto>> filtrarPagados() {
        return ResponseEntity.ok(ticketService.filtrarPagados());
    }

    @GetMapping("/filtrar-cancelados")
    public ResponseEntity<List<TicketEntradaDto>> filtrarCancelados() {
        return ResponseEntity.ok(ticketService.filtrarCancelados());
    }
}

