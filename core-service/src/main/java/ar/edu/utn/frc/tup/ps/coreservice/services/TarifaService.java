package ar.edu.utn.frc.tup.ps.coreservice.services;

import ar.edu.utn.frc.tup.ps.coreservice.entities.Tarifa;
import ar.edu.utn.frc.tup.ps.coreservice.entities.TipoVehiculo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
@Service
public interface TarifaService {

    List<Tarifa> getAll();

    Optional<Tarifa> getById(Long id);

    Tarifa create(Tarifa tarifa);

    Tarifa update(Long id, Tarifa updated);

    void delete(Long id);

    List<Tarifa> getActivas();

    Optional<Tarifa> getVigentePorTipoVehiculo(TipoVehiculo tipoVehiculo);
}
