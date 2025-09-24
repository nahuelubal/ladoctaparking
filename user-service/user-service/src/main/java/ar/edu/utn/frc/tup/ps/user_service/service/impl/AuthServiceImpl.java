package ar.edu.utn.frc.tup.ps.user_service.service.impl;

import ar.edu.utn.frc.tup.ps.user_service.configs.security.JwtUtil;
import ar.edu.utn.frc.tup.ps.user_service.dto.AuthResponse;
import ar.edu.utn.frc.tup.ps.user_service.dto.LoginRequest;
import ar.edu.utn.frc.tup.ps.user_service.entities.User;
import ar.edu.utn.frc.tup.ps.user_service.repository.UserRepository;
import ar.edu.utn.frc.tup.ps.user_service.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    @Override
    public AuthResponse login(LoginRequest loginRequest) {
        try {
            // Autentica al usuario con Spring Security
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getPassword()
                    )
            );
            // Busca el usuario en la base de datos
            User user = userRepository.findByEmail(loginRequest.getEmail())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            // Genera el token JWT
            String token = jwtUtil.generateToken(user);

            // Retorna la respuesta con token y datos del usuario
            return new AuthResponse(
                    token,
                    user.getEmail(),
                    user.getNombre(),
                    user.getRol().getNombre(),
                    new Date(System.currentTimeMillis() + 3600000)
            );
        }  catch (AuthenticationException e) {
            throw new RuntimeException("Invalid email or password");
        }
    }
}
