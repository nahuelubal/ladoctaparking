package ar.edu.utn.frc.tup.ps.gateway.config.security;

import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Filtro global JWT para el Gateway.
 * - Valida el token en cada request.
 * - Rechaza peticiones sin token o inválidas.
 * - Agrega headers con datos del usuario para los microservicios.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final JwtUtil jwtUtil;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        if ("OPTIONS".equalsIgnoreCase(String.valueOf(request.getMethod()))) {
            return chain.filter(exchange); // Deja pasar los preflight sin validar token
        }
        // 🔓 Rutas públicas que no requieren autenticación
        if (isPublicPath(path)) {
            log.debug("➡️ Ruta pública: {}", path);
            return chain.filter(exchange);
        }

        // 🧾 Obtener el token del header Authorization
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("🚫 Header Authorization ausente o inválido en {}", path);
            return unauthorized(exchange, "Falta o formato inválido del token");
        }

        String token = authHeader.substring(7);

        try {
            // 🔍 Validar token
            if (!jwtUtil.validateToken(token)) {
                log.warn("⚠️ Token inválido o expirado en {}", path);
                return unauthorized(exchange, "Token inválido o expirado");
            }

            // ✅ Extraer claims
            String email = jwtUtil.extractEmail(token);
            String role = jwtUtil.extractRole(token);
            String userId = jwtUtil.extractId(token);

            // 🧠 Loguear info del usuario autenticado
            log.info("✅ Token válido - Usuario: {} | Rol: {} | Ruta: {}", email, role, path);

            // 📨 Mutar la request con headers para los microservicios
            ServerHttpRequest mutatedRequest = request.mutate()
                    .header("X-User-Email", email)
                    .header("X-User-Role", role)
                    .header("X-User-Id", userId)
                    .build();

            // Continuar con la request
            return chain.filter(exchange.mutate().request(mutatedRequest).build());

        } catch (JwtException e) {
            log.error("❌ Error al validar token: {}", e.getMessage());
            return unauthorized(exchange, "Error al procesar token");
        } catch (Exception e) {
            log.error("⚠️ Excepción inesperada: {}", e.getMessage());
            return unauthorized(exchange, "Error interno en validación JWT");
        }
    }

    /**
     * Define qué rutas no requieren autenticación.
     */
    private boolean isPublicPath(String path) {
        return path.contains("/api/auth/login")
                || path.contains("/api/users/clientes") // registro de cliente
                || path.contains("/swagger")
                || path.contains("/v3/api-docs")
                || path.contains("/actuator")
                || path.contains("/h2-console");
    }

    /**
     * Devuelve respuesta 401 si el token es inválido o ausente.
     */
    private Mono<Void> unauthorized(ServerWebExchange exchange, String reason) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add("Error-Message", reason);
        log.warn("❌ Acceso denegado: {}", reason);
        return response.setComplete();
    }

    /**
     * Define prioridad del filtro (menor = más prioridad)
     */
    @Override
    public int getOrder() {
        return -1;
    }
}
