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

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final JwtUtil jwtUtil;

    // ⭐ Rutas públicas que NO deben validar JWT
    private static final List<String> PUBLIC_ENDPOINTS = List.of(
            "/api/auth/login",
            "/api/auth/forgot-password",
            "/api/auth/reset-password",
            "/api/users/clientes",    // crear cliente
            "/swagger",
            "/v3/api-docs",
            "/actuator",
            "/h2-console"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // ⭐ Preflight Angular
        if ("OPTIONS".equalsIgnoreCase(String.valueOf(request.getMethod()))) {
            return chain.filter(exchange);
        }

        // ⭐ Si es ruta pública → borrar token y dejar pasar
        if (isPublicPath(path)) {
            log.debug("➡️ Ruta pública: {} | Eliminando Authorization", path);

            ServerHttpRequest cleanedRequest = request.mutate()
                    .headers(h -> h.remove(HttpHeaders.AUTHORIZATION)) // 💥 ESTA LÍNEA SOLUCIONA TODO
                    .build();

            return chain.filter(exchange.mutate().request(cleanedRequest).build());
        }

        // 🧾 Leer header Authorization
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("🚫 Header Authorization inválido en {}", path);
            return unauthorized(exchange, "Falta token o formato incorrecto");
        }

        String token = authHeader.substring(7);

        try {
            if (!jwtUtil.validateToken(token)) {
                log.warn("⚠️ Token inválido o expirado en {}", path);
                return unauthorized(exchange, "Token inválido o expirado");
            }

            // Extraer claims
            String email = jwtUtil.extractEmail(token);
            String role = jwtUtil.extractRole(token);
            String userId = jwtUtil.extractId(token);

            log.info("🔐 Token OK | Usuario: {} | Rol: {} | Ruta: {}", email, role, path);

            // Mutar request con headers internos
            ServerHttpRequest mutatedRequest = request.mutate()
                    .header("X-User-Email", email)
                    .header("X-User-Role", role)
                    .header("X-User-Id", userId)
                    .build();

            return chain.filter(exchange.mutate().request(mutatedRequest).build());

        } catch (JwtException e) {
            log.error("❌ Error procesando token: {}", e.getMessage());
            return unauthorized(exchange, "Token inválido");
        }
    }

    private boolean isPublicPath(String path) {
        return PUBLIC_ENDPOINTS.stream().anyMatch(path::startsWith);
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String reason) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add("Error-Message", reason);
        return response.setComplete();
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
