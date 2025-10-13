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
                // Rutas hacia user-service - clientes
                .route("user-service-clientes", r -> r.path("/api/users/clientes/**")
                        .filters(f -> f.stripPrefix(0)
                                .addRequestHeader("Authorization", "#{request.headers['Authorization']}"))
                        .uri("http://user-service:8081"))
                // Rutas hacia user-service - empleados
                .route("user-service-empleados", r -> r.path("/api/users/empleados/**")
                        .filters(f -> f.stripPrefix(0)
                                .addRequestHeader("Authorization", "#{request.headers['Authorization']}"))
                        .uri("http://user-service:8081"))
                // Rutas hacia autenticación
                .route("user-service-auth", r -> r.path("/api/auth/**")
                        .filters(f -> f.stripPrefix(0))
                        .uri("http://user-service:8081"))
                .route("core-service-ticket", r -> r.path("/api/ticket/**")
                        .filters(f -> f.stripPrefix(0))
                        .uri("http://core-service:8082"))
                .build();
    }
    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4200")); // Angular dev server
        config.setAllowCredentials(true);
        config.setAllowedMethods(Arrays.asList("GET","POST","PUT","DELETE","OPTIONS"));
        config.setAllowedHeaders(List.of("*"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return new CorsWebFilter(source);
    }
}
