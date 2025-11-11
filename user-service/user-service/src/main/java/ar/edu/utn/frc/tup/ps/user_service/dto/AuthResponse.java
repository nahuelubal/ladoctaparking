package ar.edu.utn.frc.tup.ps.user_service.dto;

import ar.edu.utn.frc.tup.ps.user_service.entities.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private Integer idUsuario;
    private String token;
    private String email;
    private String nombre;
    private String rol;
    private Date expiresAt;
}
