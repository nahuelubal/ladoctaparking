package ar.edu.utn.frc.tup.ps.coreservice.services.impl;

import ar.edu.utn.frc.tup.ps.coreservice.dto.UserInfoDTO;
import lombok.RequiredArgsConstructor;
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

    private static final String BASE_URL = "http://gateway-service:8080/api/usuarios";

    /**
     * Obtiene el objeto completo de información del usuario.
     */
    public UserInfoDTO obtenerUsuarioPorId(Long usuarioId) {
        try {
            return webClientBuilder
                    .baseUrl(BASE_URL)
                    .build()
                    .get()
                    .uri("/{id}/info", usuarioId)
                    .retrieve()
                    .bodyToMono(UserInfoDTO.class)
                    .block(); // 🔸 Bloqueante: simple para desarrollo/demo
        } catch (WebClientResponseException.NotFound e) {
            System.err.println("⚠ Usuario no encontrado: " + usuarioId);
            return null;
        } catch (Exception e) {
            System.err.println("❌ Error consultando user-service: " + e.getMessage());
            return null;
        }
    }

    /**
     * Obtiene únicamente el email de un usuario (utilizado para notificaciones).
     */
    public String obtenerEmailUsuario(Long usuarioId) {
        try {
            UserInfoDTO user = obtenerUsuarioPorId(usuarioId);
            return (user != null) ? user.getEmail() : null;
        } catch (Exception e) {
            System.err.println("⚠ No se pudo obtener el email del usuario " + usuarioId + ": " + e.getMessage());
            return null;
        }
    }

    /**
     * Obtiene el nombre del usuario para personalizar el saludo.
     */
    public String obtenerNombreUsuario(Long usuarioId) {
        try {
            UserInfoDTO user = obtenerUsuarioPorId(usuarioId);
            return (user != null) ? user.getNombre() : "Usuario";
        } catch (Exception e) {
            System.err.println("⚠ No se pudo obtener el nombre del usuario " + usuarioId + ": " + e.getMessage());
            return "Usuario";
        }
    }
}
