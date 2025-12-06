package ar.edu.utn.frc.tup.ps.user_service.service;

public interface EmailService {

    void sendEmail(String to, String subject, String bodyHtml);
}
