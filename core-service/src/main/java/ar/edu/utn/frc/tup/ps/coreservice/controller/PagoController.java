package ar.edu.utn.frc.tup.ps.coreservice.controller;
import ar.edu.utn.frc.tup.ps.coreservice.dto.PagoCreacionDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.PagoDTO;
import ar.edu.utn.frc.tup.ps.coreservice.entities.MetodoPago;
import ar.edu.utn.frc.tup.ps.coreservice.services.PagoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pagos")
@RequiredArgsConstructor
public class PagoController {

    private final PagoService pagoService;

    // 🔹 Crear un nuevo pago (genera el link de Mercado Pago si corresponde)
    @PostMapping("/post")
    public ResponseEntity<PagoDTO> crearPago(@RequestBody PagoCreacionDTO dto) {
        PagoDTO pago = pagoService.crearPago(dto);
        return ResponseEntity.ok(pago);
    }
    @PostMapping("/crear-pago-abono/{abonoId}")
    public ResponseEntity<PagoDTO> crearPagoAbono(
            @PathVariable Long abonoId,
            @RequestParam Long metodoPagoId) {
        PagoDTO dto = pagoService.crearPagoAbono(abonoId, metodoPagoId);
        return ResponseEntity.ok(dto);
    }

    // 🔹 Marcar un pago como completado (cuando Mercado Pago redirige a éxito)
    @PutMapping("/completar/{pagoId}")
    public ResponseEntity<PagoDTO> completarPago(@PathVariable Long pagoId) {
        PagoDTO pago = pagoService.completarPago(pagoId);
        return ResponseEntity.ok(pago);
    }

    // 🔹 Obtener todos los pagos (para administradores o reportes)
    @GetMapping
    public ResponseEntity<List<PagoDTO>> obtenerTodos() {
        return ResponseEntity.ok(pagoService.obtenerTodosLosPagos());
    }

    // 🔹 Obtener un pago por ID
    @GetMapping("/{id}")
    public ResponseEntity<PagoDTO> obtenerPorId(@PathVariable Long id) {
        return pagoService.obtenerPagoPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 🔹 Obtener los pagos asociados a un ticket específico
    @GetMapping("/ticket/{ticketId}")
    public ResponseEntity<List<PagoDTO>> obtenerPorTicket(@PathVariable Long ticketId) {
        return ResponseEntity.ok(pagoService.obtenerPagosPorTicket(ticketId));
    }
    @GetMapping("/metodospago")
    public ResponseEntity<List<MetodoPago>> obtenerMetodosPago() {
        return ResponseEntity.ok(pagoService.obtenerMetodosPago());
    }
    @PutMapping("/confirmar/{abonoId}")
    public ResponseEntity<String> confirmarPago(@PathVariable Long abonoId) {
        try {
            pagoService.confirmarPagoAbono(abonoId);
            return ResponseEntity.ok("Pago confirmado correctamente");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al confirmar pago: " + e.getMessage());
        }
    }
}
