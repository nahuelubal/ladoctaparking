package ar.edu.utn.frc.tup.ps.coreservice.repositories;

import ar.edu.utn.frc.tup.ps.coreservice.entities.AbonoMensual;
import ar.edu.utn.frc.tup.ps.coreservice.entities.AbonoMensual.EstadoAbono;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AbonoMensualRepository extends JpaRepository<AbonoMensual, Long> {

    /**
     * 🔹 Para listar los abonos de un usuario.
     */
    Page<AbonoMensual> findByUsuarioId(Long usuarioId, Pageable pageable);

    /**
     * 🔹 Para listar los abonos por estado (ACTIVO, VENCIDO, CANCELADO).
     */
    Page<AbonoMensual> findByEstado(EstadoAbono estado, Pageable pageable);

    /**
     * 🔹 Para enviar notificaciones cuando un abono vence en una fecha exacta.
     * Usado por el Scheduler (7 días y 1 día antes).
     */
    List<AbonoMensual> findByEstadoAndFechaFin(EstadoAbono estado, LocalDate fechaFin);

    /**
     * 🔹 Para el job que marca vencidos automáticamente.
     * Busca los ACTIVO con fecha_fin < hoy.
     */
    List<AbonoMensual> findByEstadoAndFechaFinBefore(EstadoAbono estado, LocalDate fechaFin);
    boolean existsByPatenteAndEstado(String patente, EstadoAbono estado);
    List<AbonoMensual> findByUsuarioId(Long usuarioId, Sort sort);
    List<AbonoMensual>findByUsuarioIdAndEstado(Long usuarioId, AbonoMensual.EstadoAbono estado, Sort sort);
    @Query("""
    SELECT a FROM AbonoMensual a
    WHERE a.estado = :estado
      AND a.fechaFin BETWEEN :from AND :to
""")
    List<AbonoMensual> findByEstadoAndFechaFinBetween(@Param("estado") AbonoMensual.EstadoAbono estado,
                                                      @Param("from") LocalDate from,
                                                      @Param("to") LocalDate to);

    boolean existsByPatenteAndFechaFinAfterAndFechaInicioBefore(String patente,LocalDate fecha, LocalDate fechaFin);
}
