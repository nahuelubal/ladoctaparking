package ar.edu.utn.frc.tup.ps.gateway.config;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()

                // 🔹 Rutas hacia user-service - usuarios y auth
                .route("user-service-users", r -> r.path("/api/users/**")
                        .filters(f -> f.stripPrefix(0))
                        .uri("http://user-service:8081"))
                .route("user-service-auth", r -> r.path("/api/auth/**")
                        .filters(f -> f.stripPrefix(0))
                        .uri("http://user-service:8081"))

                // 🔹 Core-service (tickets, pagos, tarifas, notificaciones, espacios, abonos)
                .route("core-service-ticket", r -> r.path("/api/tickets/**")
                        .filters(f -> f.stripPrefix(0))
                        .uri("http://core-service:8082"))
                .route("core-service-pagos", r -> r.path("/api/pagos/**")
                        .filters(f -> f.stripPrefix(0))
                        .uri("http://core-service:8082"))
                .route("core-service-tarifas", r -> r.path("/api/tarifas/**")
                        .filters(f -> f.stripPrefix(0))
                        .uri("http://core-service:8082"))
                .route("core-service-notificaciones", r -> r.path("/api/notificaciones/**")
                        .filters(f -> f.stripPrefix(0))
                        .uri("http://core-service:8082"))
                .route("core-service-espacios", r -> r.path("/api/v1/espacios/**")
                        .filters(f -> f.stripPrefix(0))
                        .uri("http://core-service:8082"))
                .route("core-service-abonos", r -> r.path("/api/v1/abonos/**")
                        .filters(f -> f.stripPrefix(0))
                        .uri("http://core-service:8082"))
                // 🔹 core-service - reservas
                .route("core-service-reservas", r -> r.path("/api/v1/reservas/**")
                        .filters(f -> f.stripPrefix(0))
                        .uri("http://core-service:8082"))
                .route("core-service-reportes", r -> r.path("/api/reportes/**")
                        .filters(f -> f.stripPrefix(0))
                        .uri("http://core-service:8082"))


                .build();
    }

    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4200"));
        config.setAllowCredentials(true);
        config.setAllowedMethods(Arrays.asList("GET","POST","PUT","DELETE","OPTIONS"));
        config.setAllowedHeaders(List.of("*"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return new CorsWebFilter(source);
    }
}
