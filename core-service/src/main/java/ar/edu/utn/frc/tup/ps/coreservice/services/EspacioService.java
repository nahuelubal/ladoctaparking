package ar.edu.utn.frc.tup.ps.coreservice.services;

import ar.edu.utn.frc.tup.ps.coreservice.dto.EspacioDTO;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Espacio;

import java.util.List;
import java.util.Map;

public interface EspacioService {
    List<EspacioDTO> getAllSpacesOrdered();
    List<EspacioDTO> getSpacesByEstado(Espacio.EstadoEspacio estado);
    Map<String, List<EspacioDTO>> getSpacesForMap();
}
