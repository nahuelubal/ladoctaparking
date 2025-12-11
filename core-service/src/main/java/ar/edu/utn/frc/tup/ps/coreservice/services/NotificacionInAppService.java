package ar.edu.utn.frc.tup.ps.coreservice.services;

import ar.edu.utn.frc.tup.ps.coreservice.dto.NotificacionInAppDTO;

import java.util.List;

public interface NotificacionInAppService {

    void crear(Long usuarioId, String rol, String mensaje);

    List<NotificacionInAppDTO> getByUsuario(Long usuarioId, String rol);

    void marcarLeida(Long id);

    void marcarTodas(Long usuarioId, String rol);
}
