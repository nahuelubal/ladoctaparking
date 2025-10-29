package ar.edu.utn.frc.tup.ps.coreservice.services.impl;
import ar.edu.utn.frc.tup.ps.coreservice.dto.NotificacionCreateDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.NotificacionDTO;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Notificacion;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.NotificacionRepository;
import ar.edu.utn.frc.tup.ps.coreservice.services.EmailService;
import ar.edu.utn.frc.tup.ps.coreservice.services.NotificacionService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class NotificacionServiceImpl implements NotificacionService {

    private final NotificacionRepository repo;
    private final EmailService emailService;
    private final ModelMapper mapper;

    @Override
    public NotificacionDTO crear(NotificacionCreateDTO dto) {
        Notificacion n = Notificacion.builder()
                .canal("EMAIL")
                .destinatario(dto.getDestinatario())
                .asunto(dto.getAsunto())
                .cuerpo(dto.getCuerpo())
                .tipo(dto.getTipo() == null ? "GENERICA" : dto.getTipo())
                .estado(dto.isEnviarAhora() ? "PENDIENTE" : "PENDIENTE") // arranca PENDIENTE igual
                .usuarioId(dto.getUsuarioId())
                .creadoEn(LocalDateTime.now())
                .build();
        n = repo.save(n);

        if (dto.isEnviarAhora()) {
            try {
                emailService.sendEmail(n.getDestinatario(), n.getAsunto(), n.getCuerpo());
                n.setEstado("ENVIADA");
                n.setEnviadoEn(LocalDateTime.now());
            } catch (Exception ex) {
                n.setEstado("FALLIDA");
                n.setError(ex.getMessage());
            }
            n = repo.save(n);
        }
        return mapper.map(n, NotificacionDTO.class);
    }

    @Override
    public Page<NotificacionDTO> listar(String destinatario, String tipo, String estado, Pageable pageable) {
        var page = repo.findByDestinatarioContainingIgnoreCaseAndTipoContainingIgnoreCaseAndEstadoContainingIgnoreCase(
                destinatario == null ? "" : destinatario,
                tipo == null ? "" : tipo,
                estado == null ? "" : estado,
                pageable
        );
        return page.map(n -> mapper.map(n, NotificacionDTO.class));
    }

    @Override
    public NotificacionDTO obtener(Long id) {
        var n = repo.findById(id).orElseThrow();
        return mapper.map(n, NotificacionDTO.class);
    }

    @Override
    public void reenviar(Long id) {
        var n = repo.findById(id).orElseThrow();
        try {
            emailService.sendEmail(n.getDestinatario(), n.getAsunto(), n.getCuerpo());
            n.setEstado("ENVIADA");
            n.setEnviadoEn(LocalDateTime.now());
            n.setError(null);
        } catch (Exception ex) {
            n.setEstado("FALLIDA");
            n.setError(ex.getMessage());
        }
        repo.save(n);
    }
}
