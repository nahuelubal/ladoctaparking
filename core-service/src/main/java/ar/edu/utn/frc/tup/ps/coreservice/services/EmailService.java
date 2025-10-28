package ar.edu.utn.frc.tup.ps.coreservice.services;

public interface EmailService {

    /**
     * Envía un correo simple de texto plano.
     *
     * @param to       dirección de correo del destinatario
     * @param subject  asunto del correo
     * @param body     cuerpo del mensaje
     */
    void sendEmail(String to, String subject, String body);
}
