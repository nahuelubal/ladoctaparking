package ar.edu.utn.frc.tup.ps.coreservice.repositories;

import ar.edu.utn.frc.tup.ps.coreservice.entities.NotificacionInApp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificacionInAppRepository extends JpaRepository<NotificacionInApp, Long> {

    List<NotificacionInApp> findByUsuarioIdOrderByFechaDesc(Long usuarioId);

    List<NotificacionInApp> findByUsuarioIdAndRolOrderByFechaDesc(Long usuarioId, String rol);
}
