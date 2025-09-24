package ar.edu.utn.frc.tup.ps.user_service.service;

import ar.edu.utn.frc.tup.ps.user_service.dto.AuthResponse;
import ar.edu.utn.frc.tup.ps.user_service.dto.LoginRequest;
import org.springframework.stereotype.Service;

@Service
public interface AuthService {
    AuthResponse login(LoginRequest loginRequest);
}
