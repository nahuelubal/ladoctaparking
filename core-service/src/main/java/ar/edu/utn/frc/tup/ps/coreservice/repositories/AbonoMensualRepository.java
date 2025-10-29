package ar.edu.utn.frc.tup.ps.coreservice.repositories;

import ar.edu.utn.frc.tup.ps.coreservice.entities.AbonoMensual;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AbonoMensualRepository extends JpaRepository<AbonoMensual, Long> {
    List<AbonoMensual> findByEstadoAndFechaFin(AbonoMensual.EstadoAbono estado, LocalDate fechaFin);

}
