package ar.edu.utn.frc.tup.ps.coreservice.repositories;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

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
    @Query("""
    SELECT r FROM Reserva r
    WHERE r.patente = :patente
      AND r.estado = 'ACTIVA'
      AND :now BETWEEN r.fechaInicio AND r.fechaFin
""")
    Optional<Reserva> findReservaActiva(
            String patente,
            LocalDateTime now
    );
    @Query("""
        SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END
        FROM Reserva r
        WHERE r.id <> :id
        AND r.espacio.id = :espacioId
        AND (r.fechaInicio <= :fin AND r.fechaFin >= :inicio)
        """)
    boolean existeReservaSuperpuestaModificar(Long id,
                                              LocalDateTime inicio,
                                              LocalDateTime fin,
                                              Long espacioId);
    @Query("""
    SELECT r FROM Reserva r
    WHERE r.espacio.id = :espacioId
      AND r.id <> :reservaId
      AND (
            (r.fechaInicio <= :fin AND r.fechaFin >= :inicio)
          )
      AND r.estado = 'ACTIVA'
""")
    List<Reserva> findSolapadasExcluyendo(
            Long reservaId,
            Long espacioId,
            LocalDateTime inicio,
            LocalDateTime fin
    );
    @Query("""
        SELECT r FROM Reserva r
        WHERE UPPER(r.patente) = UPPER(:patente)
          AND r.estado = ar.edu.utn.frc.tup.ps.coreservice.entities.Reserva.EstadoReserva.ACTIVA
          AND r.fechaInicio < :fin
          AND r.fechaFin > :inicio
        """)
    List<Reserva> findReservasPorPatenteSuperpuestas(String patente,
                                                     LocalDateTime inicio,
                                                     LocalDateTime fin);

    @Query("""
        SELECT r FROM Reserva r
        WHERE r.id <> :reservaId
          AND UPPER(r.patente) = UPPER(:patente)
          AND r.estado = ar.edu.utn.frc.tup.ps.coreservice.entities.Reserva.EstadoReserva.ACTIVA
          AND r.fechaInicio < :fin
          AND r.fechaFin > :inicio
        """)
    List<Reserva> findSolapadasPorPatenteExcluyendo(Long reservaId,
                                                    String patente,
                                                    LocalDateTime inicio,
                                                    LocalDateTime fin);


}
