package ar.edu.utn.frc.tup.ps.coreservice.services;
import ar.edu.utn.frc.tup.ps.coreservice.dto.NotificacionCreateDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.NotificacionDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NotificacionService {
    NotificacionDTO crear(NotificacionCreateDTO dto);
    Page<NotificacionDTO> listar(String destinatario, String tipo, String estado, Pageable pageable);
    NotificacionDTO obtener(Long id);
    void reenviar(Long id);
}
