package ar.edu.utn.frc.tup.ps.coreservice.services.Impl;

import ar.edu.utn.frc.tup.ps.coreservice.dto.EspacioDTO;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Espacio;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.EspacioRepository;
import ar.edu.utn.frc.tup.ps.coreservice.services.EspacioService;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@AllArgsConstructor
public class EspacioServiceImpl implements EspacioService {

    private final EspacioRepository espacioRepository;
    private final ModelMapper modelMapper; // 👈 ya usás ModelMapper en tu proyecto

    private EspacioDTO toDTO(Espacio espacio) {
        EspacioDTO dto = new EspacioDTO();
        dto.setId(espacio.getId());
        dto.setCodigo(espacio.getCodigo());
        dto.setEstado(espacio.getEstado().name());
        dto.setTipoVehiculoId(
                espacio.getTipoVehiculo() != null ? espacio.getTipoVehiculo().getId() : null
        );
        return dto;
    }

    @Override
    public List<EspacioDTO> getAllSpacesOrdered() {
        return espacioRepository.findAllByOrderByCodigoAsc()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    public List<EspacioDTO> getSpacesByEstado(Espacio.EstadoEspacio estado) {
        return espacioRepository.findByEstado(estado)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    public Map<String, List<EspacioDTO>> getSpacesForMap() {
        List<Espacio> all = espacioRepository.findAllByOrderByCodigoAsc();

        Map<String, List<EspacioDTO>> result = new LinkedHashMap<>();
        result.put("allSpaces", all.stream().map(this::toDTO).toList());
        result.put("freeSpaces", all.stream()
                .filter(e -> e.getEstado() == Espacio.EstadoEspacio.LIBRE)
                .map(this::toDTO)
                .toList());
        result.put("occupiedSpaces", all.stream()
                .filter(e -> e.getEstado() == Espacio.EstadoEspacio.OCUPADO)
                .map(this::toDTO)
                .toList());
        result.put("reservedSpaces", all.stream()
                .filter(e -> e.getEstado() == Espacio.EstadoEspacio.RESERVADO)
                .map(this::toDTO)
                .toList());

        return result;
    }
}
