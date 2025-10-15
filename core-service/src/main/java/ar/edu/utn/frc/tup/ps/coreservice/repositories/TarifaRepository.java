package ar.edu.utn.frc.tup.ps.coreservice.repositories;

import ar.edu.utn.frc.tup.ps.coreservice.entities.Tarifa;
import ar.edu.utn.frc.tup.ps.coreservice.entities.TipoVehiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TarifaRepository extends JpaRepository<Tarifa, Long> {

    List<Tarifa> findByActivoTrue();

    @Query("""
        SELECT t FROM Tarifa t
        WHERE t.tipoVehiculo = :tipoVehiculo
        AND t.activo = true
        AND t.fechaInicio <= :fecha
        AND (t.fechaFin IS NULL OR t.fechaFin >= :fecha)
        """)
    Optional<Tarifa> findVigenteByTipoVehiculo(@Param("tipoVehiculo") TipoVehiculo tipoVehiculo,
                                               @Param("fecha") LocalDateTime fecha);

    Optional<Tarifa> findTopByTipoVehiculoAndActivoTrueOrderByFechaInicioDesc(TipoVehiculo tipoVehiculo);
}

