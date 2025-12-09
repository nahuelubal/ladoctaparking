package ar.edu.utn.frc.tup.ps.coreservice.services.impl;

import ar.edu.utn.frc.tup.ps.coreservice.dto.NotificacionInAppDTO;
import ar.edu.utn.frc.tup.ps.coreservice.entities.NotificacionInApp;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.NotificacionInAppRepository;
import ar.edu.utn.frc.tup.ps.coreservice.services.NotificacionInAppService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificacionInAppServiceImpl implements NotificacionInAppService {

    private final NotificacionInAppRepository repo;

    @Override
    public void crear(Long usuarioId, String rol, String mensaje) {
        repo.save(NotificacionInApp.builder()
                .usuarioId(usuarioId)
                .rol(rol)
                .mensaje(mensaje)
                .fecha(LocalDateTime.now())
                .leida(false)
                .build());
    }

    @Override
    public List<NotificacionInAppDTO> getByUsuario(Long usuarioId, String rol) {
        return repo.findByUsuarioIdAndRolOrderByFechaDesc(usuarioId, rol)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    public void marcarLeida(Long id) {
        repo.findById(id).ifPresent(n -> {
            n.setLeida(true);
            repo.save(n);
        });
    }

    @Override
    public void marcarTodas(Long usuarioId, String rol) {
        List<NotificacionInApp> list =
                repo.findByUsuarioIdAndRolOrderByFechaDesc(usuarioId, rol);

        list.forEach(n -> n.setLeida(true));
        repo.saveAll(list);
    }

    private NotificacionInAppDTO toDTO(NotificacionInApp n) {
        return NotificacionInAppDTO.builder()
                .id(n.getId())
                .mensaje(n.getMensaje())
                .fecha(n.getFecha())
                .leida(n.isLeida())
                .rol(n.getRol())
                .build();
    }
}
