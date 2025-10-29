package ar.edu.utn.frc.tup.ps.coreservice.dto;
import lombok.Data;

@Data
public class NotificacionCreateDTO {
    private String destinatario; // email
    private String asunto;
    private String cuerpo;       // puede venir HTML
    private String tipo;         // GENERICA si no especifican
    private Long usuarioId;      // opcional
    private boolean enviarAhora; // si true, dispara EmailService
}
