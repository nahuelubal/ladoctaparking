package ar.edu.utn.frc.tup.ps.coreservice.repositories;

import ar.edu.utn.frc.tup.ps.coreservice.entities.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {
    Page<Notificacion> findByDestinatarioContainingIgnoreCaseAndTipoContainingIgnoreCaseAndEstadoContainingIgnoreCase(
            String destinatario, String tipo, String estado, Pageable pageable);
}
