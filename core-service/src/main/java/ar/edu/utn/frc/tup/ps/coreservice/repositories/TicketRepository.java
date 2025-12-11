package ar.edu.utn.frc.tup.ps.coreservice.repositories;


import ar.edu.utn.frc.tup.ps.coreservice.entities.EstadoTicket;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    Optional<Ticket> findByCodigoUnico(String codigoUnico);
    // Buscar por patente
    Optional<Ticket> findByPatente(String patente);

    // Todos con estado específico
    List<Ticket> findByEstado(EstadoTicket estado);

    // Todos excepto un estado (útil para obtener "no activos")
    List<Ticket> findByEstadoNot(EstadoTicket estado);

    // Buscar por cualquiera de varios estados
    List<Ticket> findByEstadoIn(Collection<EstadoTicket> estados);
    @Query("SELECT t FROM Ticket t WHERE " +
            "(t.horaEntrada >= :desde AND t.horaEntrada < :hasta) " +
            "OR (t.horaSalida >= :desde AND t.horaSalida < :hasta)")
    List<Ticket> findBetweenDates(@Param("desde") LocalDateTime desde,
                                  @Param("hasta") LocalDateTime hasta);
    @Query("""
    SELECT COUNT(t) 
    FROM Ticket t 
    WHERE t.horaEntrada < :instant
      AND (t.horaSalida IS NULL OR t.horaSalida > :instant)
      AND t.estado <> ar.edu.utn.frc.tup.ps.coreservice.entities.EstadoTicket.CANCELADO
""")
    long countActivosEn(@Param("instant") LocalDateTime instant);
    boolean existsByPatenteAndEstadoIn(String patente, List<EstadoTicket> estados);

}
