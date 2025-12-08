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

        // DEBUG: ver exactamente qué mail se está intentando enviar
        System.out.println("📨 NUEVA NOTIFICACIÓN");
        System.out.println("Destinatario: " + dto.getDestinatario());
        System.out.println("Asunto: " + dto.getAsunto());
        System.out.println("Cuerpo HTML:");
        System.out.println(dto.getCuerpo());
        System.out.println("--------------------------------------");

        Notificacion n = Notificacion.builder()
                .canal("EMAIL")
                .destinatario(dto.getDestinatario())
                .asunto(dto.getAsunto())
                .cuerpo(dto.getCuerpo())
                .tipo(dto.getTipo() == null ? "GENERICA" : dto.getTipo())
                .estado("PENDIENTE") // siempre arranca así
                .usuarioId(dto.getUsuarioId())
                .creadoEn(LocalDateTime.now())
                .build();

        n = repo.save(n);

        // Si debe enviarse ahora, entonces enviamos
        if (dto.isEnviarAhora()) {
            try {
                System.out.println("🚀 Enviando email...");
                emailService.sendEmail(n.getDestinatario(), n.getAsunto(), n.getCuerpo());

                n.setEstado("ENVIADA");
                n.setEnviadoEn(LocalDateTime.now());

                System.out.println("✅ Email enviado correctamente.");

            } catch (Exception ex) {

                System.err.println("❌ ERROR al enviar email:");
                System.err.println("Mensaje: " + ex.getMessage());

                // MOSTRAR EL ERROR REAL
                ex.printStackTrace();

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
