package ar.edu.utn.frc.tup.ps.user_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificacionCreateDTO {
    private String destinatario;
    private String asunto;
    private String cuerpo;
    private String tipo;
    private Integer usuarioId;
    private boolean enviarAhora;
}
