package ar.edu.utn.frc.tup.ps.coreservice.controller;
import ar.edu.utn.frc.tup.ps.coreservice.dto.PagoCreacionDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.PagoDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.PagoHistorialDto;
import ar.edu.utn.frc.tup.ps.coreservice.entities.MetodoPago;
import ar.edu.utn.frc.tup.ps.coreservice.services.PagoService;
import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pagos")
@RequiredArgsConstructor
@Slf4j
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
    @PostMapping("/webhook")
    public ResponseEntity<String> recibirWebhook(@RequestBody Map<String, Object> data,
                                                 @RequestParam(name = "type", required = false) String type,
                                                 @RequestParam(name = "id", required = false) String idTopic) throws MPException, MPApiException {

        log.info("📩 Webhook recibido: {}", data);
        log.info("Query params -> type: {}, id: {}", type, idTopic);

        pagoService.procesarWebhook(data, type, idTopic);

        return ResponseEntity.ok("ok");
    }
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<PagoHistorialDto>> getPagosByUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(pagoService.getPagosByUsuario(usuarioId));
    }
}
