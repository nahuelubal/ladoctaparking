package ar.edu.utn.frc.tup.ps.coreservice.repositories;


import ar.edu.utn.frc.tup.ps.coreservice.entities.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {
    Optional<Vehiculo> findByPatente(String patente);
}
