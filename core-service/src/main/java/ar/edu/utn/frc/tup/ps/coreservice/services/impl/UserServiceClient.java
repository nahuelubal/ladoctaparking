package ar.edu.utn.frc.tup.ps.coreservice.services.impl;

import ar.edu.utn.frc.tup.ps.coreservice.dto.UserInfoDTO;
import ar.edu.utn.frc.tup.ps.coreservice.services.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

/**
 * Cliente REST que se comunica con el user-service a través del API Gateway.
 * Permite obtener información de los usuarios (correo, nombre, etc.).
 */
@Service
@RequiredArgsConstructor
public class UserServiceClient {

    private final WebClient.Builder webClientBuilder;
    private final AuthService authService;

    private static final String BASE_URL = "http://gateway-service:8080/api/users";

    public UserInfoDTO obtenerUsuarioPorId(Long usuarioId) {
        try {
            // 🟦 Obtener el token REAL desde el HttpServletRequest
            String token = authService.getToken();

            if (token == null) {
                System.err.println("⚠ No se envió Authorization desde el Gateway");
                return null;
            }

            return webClientBuilder
                    .baseUrl(BASE_URL)
                    .defaultHeader("Authorization", "Bearer " + token) // 🟩 Reenviamos token al User-Service
                    .build()
                    .get()
                    .uri("/{id}", usuarioId)
                    .retrieve()
                    .bodyToMono(UserInfoDTO.class)
                    .block();

        } catch (WebClientResponseException.Unauthorized e) {
            System.err.println("❌ 401 User-Service: token inválido o no reenviado");
            return null;

        } catch (Exception e) {
            System.err.println("❌ Error consultando User-Service: " + e.getMessage());
            return null;
        }
    }

    public String obtenerEmailUsuario(Long usuarioId) {
        UserInfoDTO u = obtenerUsuarioPorId(usuarioId);
        return u != null ? u.getEmail() : null;
    }

    public String obtenerNombreUsuario(Long usuarioId) {
        UserInfoDTO u = obtenerUsuarioPorId(usuarioId);
        return u != null ? u.getNombre() : "Usuario";
    }
}
