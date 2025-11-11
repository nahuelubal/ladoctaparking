package ar.edu.utn.frc.tup.ps.coreservice.repositories;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    @Query("""
        SELECT r FROM Reserva r
        WHERE r.espacio.id = :espacioId
          AND r.estado <> 'CANCELADA'
          AND ((r.fechaInicio <= :fin AND r.fechaFin >= :inicio))
    """)
    List<Reserva> findReservasSuperpuestas(Long espacioId, LocalDateTime inicio, LocalDateTime fin);

    List<Reserva> findByUsuarioId(Long usuarioId);
    @Query("""
   SELECT r FROM Reserva r
   WHERE r.estado = 'ACTIVA'
     AND r.fechaInicio BETWEEN :desde AND :hasta
""")
    List<Reserva> findActivasEntre(LocalDateTime desde, LocalDateTime hasta);
}
