package ar.edu.utn.frc.tup.ps.coreservice.repositories;


import ar.edu.utn.frc.tup.ps.coreservice.entities.EstadoTicket;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    Optional<Ticket> findByCodigoUnico(String codigoUnico);
    List<Ticket> findByEstado(EstadoTicket estado);
}
