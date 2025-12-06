package ar.edu.utn.frc.tup.ps.coreservice.services.impl;

import ar.edu.utn.frc.tup.ps.coreservice.dto.UserInfoDTO;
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

    private static final String USER_URL = "http://gateway-service:8080/api/users";

    public UserInfoDTO obtenerUsuarioPorId(Long usuarioId) {
        try {
            return webClientBuilder
                    .build()
                    .get()
                    .uri(USER_URL + "/{id}", usuarioId)
                    .retrieve()
                    .bodyToMono(UserInfoDTO.class)
                    .block();

        } catch (WebClientResponseException.Unauthorized e) {
            System.err.println("❌ 401 al consultar users: Token inválido o faltante");
            return null;
        } catch (Exception e) {
            System.err.println("❌ Error consultando user-service: " + e.getMessage());
            return null;
        }
    }

    public String obtenerEmailUsuario(Long usuarioId) {
        UserInfoDTO user = obtenerUsuarioPorId(usuarioId);
        return (user != null) ? user.getEmail() : null;
    }

    public String obtenerNombreUsuario(Long usuarioId) {
        UserInfoDTO user = obtenerUsuarioPorId(usuarioId);
        return (user != null) ? user.getNombre() : "Usuario";
    }
}
