package ar.edu.utn.frc.tup.ps.coreservice.services.impl;


import ar.edu.utn.frc.tup.ps.coreservice.services.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Async
    @Override
    public void sendEmail(String to, String subject, String bodyHtml) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom("notificaciones@ladoctaparking.com");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(bodyHtml, true); // ✅ true = HTML

            mailSender.send(message);
            System.out.printf("✅ Email HTML enviado (sandbox) a %s con asunto '%s'%n", to, subject);
        } catch (MessagingException e) {
            System.err.printf("❌ Error al enviar email a %s: %s%n", to, e.getMessage());
        }
    }
}
