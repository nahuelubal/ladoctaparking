package ar.edu.utn.frc.tup.ps.coreservice.services.impl;

import ar.edu.utn.frc.tup.ps.coreservice.entities.Tarifa;
import ar.edu.utn.frc.tup.ps.coreservice.entities.TipoVehiculo;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.TarifaRepository;
import ar.edu.utn.frc.tup.ps.coreservice.services.TarifaService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TarifaServiceImpl implements TarifaService {

    private final TarifaRepository tarifaRepository;

    public TarifaServiceImpl(TarifaRepository tarifaRepository) {
        this.tarifaRepository = tarifaRepository;
    }
    @Override
    public List<Tarifa> getAll() {
        return tarifaRepository.findAll();
    }
    @Override
    public Optional<Tarifa> getById(Long id) {
        return tarifaRepository.findById(id);
    }
    @Override
    public Tarifa create(Tarifa tarifa) {
        tarifa.setActivo(true);
        tarifa.setFechaInicio(LocalDateTime.now());
        return tarifaRepository.save(tarifa);
    }
    @Override
    public Tarifa update(Long id, Tarifa updated) {
        Tarifa tarifaExistente = tarifaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tarifa no encontrada con ID: " + id));


        tarifaExistente.setActivo(false);
        tarifaExistente.setFechaFin(LocalDateTime.now());
        tarifaRepository.save(tarifaExistente);


        Tarifa nuevaTarifa = new Tarifa();
        nuevaTarifa.setTipoVehiculo(tarifaExistente.getTipoVehiculo());
        nuevaTarifa.setMontoPorHora(updated.getMontoPorHora());
        nuevaTarifa.setMontoPorDia(updated.getMontoPorDia());
        nuevaTarifa.setMontoMensual(updated.getMontoMensual());
        nuevaTarifa.setActivo(true);
        nuevaTarifa.setFechaInicio(LocalDateTime.now());
        nuevaTarifa.setFechaFin(null);

        return tarifaRepository.save(nuevaTarifa);
    }
    @Override
    public void delete(Long id) {
        tarifaRepository.deleteById(id);
    }
    @Override
    public List<Tarifa> getActivas() {
        return tarifaRepository.findByActivoTrue();
    }
    @Override
    public Optional<Tarifa> getVigentePorTipoVehiculo(TipoVehiculo tipoVehiculo) {
        LocalDateTime ahora = LocalDateTime.now();
        return tarifaRepository.findVigenteByTipoVehiculo(tipoVehiculo, ahora);
    }
}
