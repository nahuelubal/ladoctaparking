package ar.edu.utn.frc.tup.ps.coreservice.config;


import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder()
                .filter(addAuthorizationHeaderFilter());
    }

    /**
     * Este filtro copia automáticamente el header Authorization
     * del request entrante al WebClient.
     */
    private ExchangeFilterFunction addAuthorizationHeaderFilter() {
        return (request, next) -> {

            String authHeader = getCurrentAuthorizationHeader();

            if (authHeader != null) {
                request = ClientRequest.from(request)
                        .header("Authorization", authHeader)
                        .build();
            }

            return next.exchange(request);
        };
    }

    /**
     * Obtiene el Authorization del request actual del Gateway.
     */
    private String getCurrentAuthorizationHeader() {
        try {
            var attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs == null) return null;

            HttpServletRequest servletRequest = attrs.getRequest();
            return servletRequest.getHeader("Authorization");

        } catch (Exception ex) {
            return null;
        }
    }
}
