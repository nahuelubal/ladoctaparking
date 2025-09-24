package ar.edu.utn.frc.tup.ps.user_service.Dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {
    private Integer id;
    private String nombre;
    private String email;
    private String rol;
    private Boolean activo;
}
