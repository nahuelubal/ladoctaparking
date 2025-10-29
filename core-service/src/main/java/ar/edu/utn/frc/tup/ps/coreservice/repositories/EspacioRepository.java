package ar.edu.utn.frc.tup.ps.coreservice.repositories;

import ar.edu.utn.frc.tup.ps.coreservice.entities.Espacio;
import ar.edu.utn.frc.tup.ps.coreservice.entities.TipoVehiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EspacioRepository extends JpaRepository<Espacio, Long> {
    List<Espacio> findByEstado(Espacio.EstadoEspacio estado);
    Optional<Espacio> findFirstByTipoVehiculoAndEstado(TipoVehiculo tipoVehiculo, Espacio.EstadoEspacio estado);
    List<Espacio> findAllByOrderByCodigoAsc();
}
