package ar.edu.utn.frc.tup.ps.coreservice.services.impl;

import ar.edu.utn.frc.tup.ps.coreservice.entities.Notificacion;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.NotificacionRepository;
import ar.edu.utn.frc.tup.ps.coreservice.services.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final NotificacionRepository notificacionRepository; // 👈 agregado

    @Async
    @Override
    public void sendEmail(String to, String subject, String bodyHtml) {
        Notificacion log = Notificacion.builder()
                .canal("EMAIL")
                .destinatario(to)
                .asunto(subject)
                .cuerpo(bodyHtml)
                .tipo("GENERICA")
                .estado("PENDIENTE")
                .creadoEn(LocalDateTime.now())
                .build();

        try {
            // Construcción del mensaje
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom("notificaciones@ladoctaparking.com");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(bodyHtml, true); // ✅ HTML

            // Envío
            mailSender.send(message);

            log.setEstado("ENVIADA");
            log.setEnviadoEn(LocalDateTime.now());
            System.out.printf("✅ Email HTML enviado (sandbox) a %s con asunto '%s'%n", to, subject);

        } catch (MessagingException e) {
            log.setEstado("FALLIDA");
            log.setError(e.getMessage());
            System.err.printf("❌ Error al enviar email a %s: %s%n", to, e.getMessage());
        } catch (Exception e) {
            log.setEstado("FALLIDA");
            log.setError(e.getMessage());
            System.err.printf("❌ Error inesperado al enviar email a %s: %s%n", to, e.getMessage());
        } finally {
            try {
                notificacionRepository.save(log); // 👈 siempre se registra
            } catch (Exception ignore) {
                System.err.println("⚠ No se pudo guardar la notificación (solo log)");
            }
        }
    }
}
