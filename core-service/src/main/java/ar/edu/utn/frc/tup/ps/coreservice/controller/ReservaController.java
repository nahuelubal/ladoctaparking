package ar.edu.utn.frc.tup.ps.coreservice.controller;
import ar.edu.utn.frc.tup.ps.coreservice.dto.CrearReservaRequest;
import ar.edu.utn.frc.tup.ps.coreservice.dto.ReservaDTO;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Reserva;
import ar.edu.utn.frc.tup.ps.coreservice.services.ReservaService;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reservas")
@RequiredArgsConstructor
public class ReservaController {

    private final ReservaService reservaService;

    private ReservaDTO toDto(Reserva r) {
        ReservaDTO dto = new ReservaDTO();
        dto.setId(r.getId());
        dto.setUsuarioId(r.getUsuarioId());
        dto.setEspacioId(r.getEspacio().getId());
        dto.setTipoVehiculoId(r.getTipoVehiculo().getId());
        dto.setEstado(r.getEstado().name());
        dto.setFechaInicio(r.getFechaInicio());
        dto.setFechaFin(r.getFechaFin());
        dto.setPatente(r.getPatente());
        return dto;
    }

    // crear
    @PostMapping
    public ResponseEntity<ReservaDTO> crear(@RequestBody CrearReservaRequest request) {
        Reserva r = reservaService.crearReserva(request);
        return ResponseEntity.ok(toDto(r));
    }

    // listar
    @GetMapping
    public ResponseEntity<List<ReservaDTO>> listar(@RequestParam(required = false) Long usuarioId) {
        List<ReservaDTO> list = reservaService.listarReservas(usuarioId)
                .stream().map(this::toDto).toList();
        return ResponseEntity.ok(list);
    }

    // obtener
    @GetMapping("/{id}")
    public ResponseEntity<ReservaDTO> obtener(@PathVariable Long id) {
        Reserva r = reservaService.obtenerReserva(id);
        return ResponseEntity.ok(toDto(r));
    }

    // cancelar
    @PutMapping("/{id}/cancelar")
    public ResponseEntity<ReservaDTO> cancelar(@PathVariable Long id) {
        Reserva r = reservaService.cancelarReserva(id);
        return ResponseEntity.ok(toDto(r));
    }

    // modificar
    @PutMapping("/{id}")
    public ResponseEntity<ReservaDTO> modificar(
            @PathVariable Long id,
            @RequestBody CrearReservaRequest request) {
        return ResponseEntity.ok(reservaService.modificarReserva(id, request));
    }

    // disponibilidad excluyendo la misma reserva (clave)
    @GetMapping("/disponible")
    public ResponseEntity<Boolean> disponible(
            @RequestParam Long reservaId,
            @RequestParam Long espacioId,
            @RequestParam String inicio,
            @RequestParam String fin
    ) {
        LocalDateTime inicioDt = LocalDateTime.parse(inicio);
        LocalDateTime finDt = LocalDateTime.parse(fin);

        boolean ok = reservaService.estaDisponibleExcluyendo(
                reservaId, espacioId, inicioDt, finDt
        );

        return ResponseEntity.ok(ok);
    }
    @GetMapping("/precio-estimado")
    public ResponseEntity<Double> precioEstimado(
            @RequestParam Long tipoVehiculoId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin
    ) {
        Double precio = reservaService.calcularPrecioEstimado(tipoVehiculoId, inicio, fin);
        return ResponseEntity.ok(precio);
    }
}


