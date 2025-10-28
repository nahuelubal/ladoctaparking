package ar.edu.utn.frc.tup.ps.coreservice.services.impl;

import ar.edu.utn.frc.tup.ps.coreservice.entities.Tarifa;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.TarifaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TarifaServiceImplTest {

    @Mock
    private TarifaRepository tarifaRepository;

    @InjectMocks
    private TarifaServiceImpl tarifaService;

    private Tarifa tarifa;

    @BeforeEach
    void setUp() {
        tarifa = new Tarifa();
        tarifa.setId(1L);
        tarifa.setMontoPorHora(BigDecimal.valueOf(100));
        tarifa.setActivo(true);
    }

    @Test
    void getAll_shouldReturnList() {
        when(tarifaRepository.findAll()).thenReturn(List.of(tarifa));

        List<Tarifa> result = tarifaService.getAll();

        assertEquals(1, result.size());
        verify(tarifaRepository).findAll();
    }

    @Test
    void getById_existingId_shouldReturnTarifa() {
        when(tarifaRepository.findById(1L)).thenReturn(Optional.of(tarifa));

        Optional<Tarifa> result = tarifaService.getById(1L);

        assertTrue(result.isPresent());
        assertEquals(tarifa.getId(), result.get().getId());
    }

    @Test
    void create_shouldSetActivoAndFechaInicio() {
        when(tarifaRepository.save(any())).thenReturn(tarifa);

        Tarifa result = tarifaService.create(tarifa);

        assertTrue(result.getActivo());
        assertNotNull(result.getFechaInicio());
        verify(tarifaRepository).save(tarifa);
    }

    @Test
    void update_existingTarifa_shouldReturnUpdated() {
        Tarifa updated = new Tarifa();
        updated.setMontoPorHora(BigDecimal.valueOf(200));

        when(tarifaRepository.findById(1L)).thenReturn(Optional.of(tarifa));
        when(tarifaRepository.save(any())).thenReturn(tarifa);

        Tarifa result = tarifaService.update(1L, updated);

        assertEquals(BigDecimal.valueOf(200), result.getMontoPorHora());
    }

    @Test
    void delete_shouldCallRepository() {
        tarifaService.delete(1L);
        verify(tarifaRepository).deleteById(1L);
    }
}
