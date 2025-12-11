package ar.edu.utn.frc.tup.ps.coreservice.dto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NotificacionCreateDTO {
    private String destinatario; // email
    private String asunto;
    private String cuerpo;       // puede venir HTML
    private String tipo;         // GENERICA si no especifican
    private Long usuarioId;      // opcional
    private boolean enviarAhora; // si true, dispara EmailService
}
