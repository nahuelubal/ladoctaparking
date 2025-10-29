package ar.edu.utn.frc.tup.ps.coreservice.controller;

import ar.edu.utn.frc.tup.ps.coreservice.dto.EspacioDTO;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Espacio;
import ar.edu.utn.frc.tup.ps.coreservice.services.EspacioService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/espacios")
//@CrossOrigin(origins = "*")
@AllArgsConstructor

public class EspacioController {

    private final EspacioService espacioService;

    //Endpoint para tu mapa visual
    @GetMapping("/map")
    public ResponseEntity<Map<String, List<EspacioDTO>>> getSpacesForMap() {
        return ResponseEntity.ok(espacioService.getSpacesForMap());
    }

    //Endpoint general o filtrado por estado
    @GetMapping
    public ResponseEntity<List<EspacioDTO>> getSpacesByEstado(
            @RequestParam(required = false) Espacio.EstadoEspacio estado) {

        if (estado != null) {
            return ResponseEntity.ok(espacioService.getSpacesByEstado(estado));
        }

        return ResponseEntity.ok(espacioService.getAllSpacesOrdered());
    }
}
