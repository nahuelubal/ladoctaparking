package ar.edu.utn.frc.tup.ps.coreservice.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NotificacionDTO {
    private Long id;
    private String canal;
    private String destinatario;
    private String asunto;
    private String cuerpo;
    private String tipo;
    private String estado;
    private Long usuarioId;
    private LocalDateTime creadoEn;
    private LocalDateTime enviadoEn;
    private String error;
}
