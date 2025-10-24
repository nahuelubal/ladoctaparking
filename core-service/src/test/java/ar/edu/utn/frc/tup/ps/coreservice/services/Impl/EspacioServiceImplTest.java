package ar.edu.utn.frc.tup.ps.coreservice.services.Impl;

import ar.edu.utn.frc.tup.ps.coreservice.dto.EspacioDTO;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Espacio;
import ar.edu.utn.frc.tup.ps.coreservice.entities.TipoVehiculo;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.EspacioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EspacioServiceImplTest {

    @Mock
    private EspacioRepository espacioRepository;

    @InjectMocks
    private EspacioServiceImpl espacioService;

    private Espacio libre;
    private Espacio ocupado;
    private Espacio reservado;

    @BeforeEach
    void setUp() {
        TipoVehiculo auto = new TipoVehiculo();
        auto.setId(1L);
        auto.setNombre("Auto");

        libre = new Espacio(1L, "A1", Espacio.EstadoEspacio.LIBRE, auto);
        ocupado = new Espacio(2L, "A2", Espacio.EstadoEspacio.OCUPADO, auto);
        reservado = new Espacio(3L, "A3", Espacio.EstadoEspacio.RESERVADO, auto);
    }

    @Test
    void getAllSpacesOrdered_ShouldReturnAllMappedDTOs() {
        when(espacioRepository.findAllByOrderByCodigoAsc()).thenReturn(List.of(libre, ocupado, reservado));

        List<EspacioDTO> result = espacioService.getAllSpacesOrdered();

        assertThat(result).hasSize(3);
        assertThat(result.get(0).getCodigo()).isEqualTo("A1");
        assertThat(result.get(0).getEstado()).isEqualTo("LIBRE");
        assertThat(result.get(0).getTipoVehiculoId()).isEqualTo(1L);
    }

    @Test
    void getSpacesByEstado_ShouldFilterCorrectly() {
        when(espacioRepository.findByEstado(Espacio.EstadoEspacio.LIBRE)).thenReturn(List.of(libre));

        List<EspacioDTO> result = espacioService.getSpacesByEstado(Espacio.EstadoEspacio.LIBRE);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCodigo()).isEqualTo("A1");
        assertThat(result.get(0).getEstado()).isEqualTo("LIBRE");
    }

    @Test
    void getSpacesForMap_ShouldGroupByEstado() {
        when(espacioRepository.findAllByOrderByCodigoAsc()).thenReturn(List.of(libre, ocupado, reservado));

        Map<String, List<EspacioDTO>> map = espacioService.getSpacesForMap();

        assertThat(map.get("allSpaces")).hasSize(3);
        assertThat(map.get("freeSpaces")).hasSize(1);
        assertThat(map.get("occupiedSpaces")).hasSize(1);
        assertThat(map.get("reservedSpaces")).hasSize(1);
    }
}
