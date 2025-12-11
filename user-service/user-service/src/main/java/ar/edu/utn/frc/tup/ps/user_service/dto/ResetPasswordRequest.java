package ar.edu.utn.frc.tup.ps.user_service.dto;

import lombok.Data;

@Data
public class ResetPasswordRequest {
    private String token;
    private String newPassword;
}
