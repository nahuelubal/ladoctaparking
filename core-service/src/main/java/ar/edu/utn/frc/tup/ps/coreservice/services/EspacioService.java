package ar.edu.utn.frc.tup.ps.coreservice.services;

import ar.edu.utn.frc.tup.ps.coreservice.dto.EspacioDTO;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Espacio;
import ar.edu.utn.frc.tup.ps.coreservice.entities.TipoVehiculo;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface EspacioService {
    List<EspacioDTO> getAllSpacesOrdered();
    List<EspacioDTO> getSpacesByEstado(Espacio.EstadoEspacio estado);
    Map<String, List<EspacioDTO>> getSpacesForMap();

}
