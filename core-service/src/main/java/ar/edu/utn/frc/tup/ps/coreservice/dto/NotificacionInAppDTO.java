package ar.edu.utn.frc.tup.ps.coreservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificacionInAppDTO {

    private Long id;
    private String mensaje;
    private LocalDateTime fecha;
    private boolean leida;
    private String rol;
}
