package ar.edu.utn.frc.tup.ps.user_service.controller;

import ar.edu.utn.frc.tup.ps.user_service.dto.AuthResponse;
import ar.edu.utn.frc.tup.ps.user_service.dto.ForgotPasswordRequest;
import ar.edu.utn.frc.tup.ps.user_service.dto.LoginRequest;
import ar.edu.utn.frc.tup.ps.user_service.dto.ResetPasswordRequest;
import ar.edu.utn.frc.tup.ps.user_service.service.AuthService;
import ar.edu.utn.frc.tup.ps.user_service.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService,
                          UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }
    // 🔹 Paso 1: el usuario pide reset por email
    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        userService.solicitarResetPassword(request.getEmail());
        return ResponseEntity.ok().build();
    }

    // 🔹 Paso 2: el usuario envía token + nueva contraseña
    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@RequestBody ResetPasswordRequest request) {
        userService.resetearPassword(request.getToken(), request.getNewPassword());
        return ResponseEntity.ok().build();
    }
}
