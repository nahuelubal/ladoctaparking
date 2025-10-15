package ar.edu.utn.frc.tup.ps.coreservice.repositories;

import ar.edu.utn.frc.tup.ps.coreservice.entities.TipoVehiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TipoVehiculoRepository extends JpaRepository<TipoVehiculo,Long> {
}
