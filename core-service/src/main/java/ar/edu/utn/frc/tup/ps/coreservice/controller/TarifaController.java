package ar.edu.utn.frc.tup.ps.coreservice.controller;


import ar.edu.utn.frc.tup.ps.coreservice.entities.Tarifa;
import ar.edu.utn.frc.tup.ps.coreservice.entities.TipoVehiculo;
import ar.edu.utn.frc.tup.ps.coreservice.services.TarifaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/tarifas")
@RequiredArgsConstructor
public class TarifaController {

    private final TarifaService tarifaService;

    // ✅ Este endpoint hace pasar el test "testGetAllTarifas"
    // porque el test hace GET /api/tarifas
    @GetMapping
    public ResponseEntity<List<Tarifa>> getAll() {
        return ResponseEntity.ok(tarifaService.getAll());
    }

    // 🔹 Obtener solo las activas (opcional, no afecta test)
    @GetMapping("/activas")
    public ResponseEntity<List<Tarifa>> getActivas() {
        return ResponseEntity.ok(tarifaService.getActivas());
    }

    // 🔹 Obtener por ID
    @GetMapping("/{id}")
    public ResponseEntity<Tarifa> getById(@PathVariable Long id) {
        return tarifaService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 🔹 Crear nueva tarifa
    @PostMapping
    public ResponseEntity<Tarifa> create(@RequestBody Tarifa tarifa) {
        return ResponseEntity.ok(tarifaService.create(tarifa));
    }

    // 🔹 Actualizar tarifa existente
    @PutMapping("/{id}")
    public ResponseEntity<Tarifa> update(@PathVariable Long id, @RequestBody Tarifa tarifa) {
        return ResponseEntity.ok(tarifaService.update(id, tarifa));
    }

    // 🔹 Eliminar tarifa
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        tarifaService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // 🔹 Obtener tarifa vigente por tipo de vehículo
    @GetMapping("/vigente/{tipoVehiculoId}")
    public ResponseEntity<Tarifa> getVigentePorTipoVehiculo(@PathVariable Long tipoVehiculoId) {
        TipoVehiculo tipoVehiculo = new TipoVehiculo();
        tipoVehiculo.setId(tipoVehiculoId);
        return tarifaService.getVigentePorTipoVehiculo(tipoVehiculo)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
