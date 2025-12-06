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

    @Override
    @Async
    public void sendEmail(String to, String subject, String body) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, true);
            helper.setFrom("notificaciones@ladoctaparking.com");

            // Enviar correo
            mailSender.send(mimeMessage);

            System.out.println("✅ Email enviado correctamente a " + to);

        } catch (Exception e) {
            // NO reintentar, NO volver a enviar
            System.err.println("❌ Error al enviar email a " + to + ": " + e.getMessage());

            // IMPORTANTE: el EmailService NO maneja estados de notificaciones.
            // Ese control debe hacerlo NotificacionService, si lo necesitás.
        }
    }
}
