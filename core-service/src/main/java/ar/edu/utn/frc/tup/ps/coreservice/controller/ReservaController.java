package ar.edu.utn.frc.tup.ps.coreservice.controller;
import ar.edu.utn.frc.tup.ps.coreservice.dto.CrearReservaRequest;
import ar.edu.utn.frc.tup.ps.coreservice.dto.ReservaDTO;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Reserva;
import ar.edu.utn.frc.tup.ps.coreservice.services.ReservaService;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reservas")
@RequiredArgsConstructor
public class ReservaController {

    private final ReservaService reservaService;

    // 🟢 Mapeo manual a DTO (evita errores de proxies con ModelMapper)
    private ReservaDTO toDto(Reserva r) {
        ReservaDTO dto = new ReservaDTO();
        dto.setId(r.getId());
        dto.setUsuarioId(r.getUsuarioId());
        dto.setEspacioId(r.getEspacio() != null ? r.getEspacio().getId() : null);
        dto.setTipoVehiculoId(r.getTipoVehiculo() != null ? r.getTipoVehiculo().getId() : null);
        dto.setEstado(r.getEstado() != null ? r.getEstado().name() : null);
        dto.setFechaInicio(r.getFechaInicio());
        dto.setFechaFin(r.getFechaFin());
        dto.setPatente(r.getPatente()); // 👈 nuevo campo agregado
        return dto;
    }

    // =======================
    //       POST /crear
    // =======================
    @PostMapping
    public ResponseEntity<ReservaDTO> crear(@RequestBody CrearReservaRequest request) {
        Reserva r = reservaService.crearReserva(request);

        // 🔍 Forzamos inicialización de proxies para evitar LazyInitializationException
        Hibernate.initialize(r.getEspacio());
        Hibernate.initialize(r.getTipoVehiculo());

        System.out.println("🟢 Reserva creada correctamente:");
        System.out.println("   ID = " + r.getId());
        System.out.println("   Usuario = " + r.getUsuarioId());
        System.out.println("   Espacio = " + (r.getEspacio() != null ? r.getEspacio().getId() : "null"));
        System.out.println("   TipoVehiculo = " + (r.getTipoVehiculo() != null ? r.getTipoVehiculo().getId() : "null"));
        System.out.println("   Patente = " + r.getPatente());
        System.out.println("   Estado = " + r.getEstado());

        return ResponseEntity.ok(toDto(r));
    }

    // =======================
    //       GET /{id}
    // =======================
    @GetMapping("/{id}")
    public ResponseEntity<ReservaDTO> obtener(@PathVariable Long id) {
        Reserva r = reservaService.obtenerReserva(id);
        Hibernate.initialize(r.getEspacio());
        Hibernate.initialize(r.getTipoVehiculo());
        return ResponseEntity.ok(toDto(r));
    }

    // =======================
    //     GET /listar
    // =======================
    @GetMapping
    public ResponseEntity<List<ReservaDTO>> listar(@RequestParam(required = false) Long usuarioId) {
        List<ReservaDTO> list = reservaService.listarReservas(usuarioId).stream()
                .peek(r -> {
                    Hibernate.initialize(r.getEspacio());
                    Hibernate.initialize(r.getTipoVehiculo());
                })
                .map(this::toDto)
                .toList();

        return ResponseEntity.ok(list);
    }

    // =======================
    //    PUT /{id}/cancelar
    // =======================
    @PutMapping("/{id}/cancelar")
    public ResponseEntity<ReservaDTO> cancelar(@PathVariable Long id) {
        Reserva r = reservaService.cancelarReserva(id);
        Hibernate.initialize(r.getEspacio());
        Hibernate.initialize(r.getTipoVehiculo());
        return ResponseEntity.ok(toDto(r));
    }
}
