package ar.edu.utn.frc.tup.ps.coreservice.repositories;

import ar.edu.utn.frc.tup.ps.coreservice.entities.EstadoPago;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Long> {
    List<Pago> findByTicketId(Long ticketId);
    List<Pago> findByTicketIdAndEstado(Long ticketId, EstadoPago estadoPago);
    Pago getByAbono_Id(Long abonoId);
}

