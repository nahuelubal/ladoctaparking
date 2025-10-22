package ar.edu.utn.frc.tup.ps.coreservice.repositories;


import ar.edu.utn.frc.tup.ps.coreservice.entities.EstadoTicket;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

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

}
