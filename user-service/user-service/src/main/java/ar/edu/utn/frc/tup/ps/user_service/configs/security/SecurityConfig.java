package ar.edu.utn.frc.tup.ps.user_service.configs.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;


@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserDetailsService userDetailsService;
    private final JwtFilter jwtFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(auth -> auth

                        // ⭐ Preflight Angular
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // ⭐ Swagger público
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html/**",
                                "/v3/api-docs/**",
                                "/v3/api-docs.yaml",
                                "/v3/api-docs/swagger-config"
                        ).permitAll()

                        // ⭐ H2 Console público
                        .requestMatchers("/h2-console/**").permitAll()

                        // ⭐⭐⭐ ENDPOINTS DE AUTENTICACIÓN PÚBLICOS
                        .requestMatchers("/api/auth/login").permitAll()
                        .requestMatchers("/api/auth/forgot-password").permitAll()
                        .requestMatchers("/api/auth/reset-password").permitAll()

                        // ─────────────────────────────────────────────
                        // ⭐ CLIENTES
                        // Registrar cliente → PÚBLICO
                        .requestMatchers(HttpMethod.POST, "/api/users/clientes").permitAll()

                        // Obtener clientes → según preferencia (público aquí)
                        .requestMatchers(HttpMethod.GET, "/api/users/clientes").permitAll()

                        // Cliente autenticado modifica sus datos
                        .requestMatchers("/api/users/cliente/**").hasRole("CLIENTE")
                        // ─────────────────────────────────────────────

                        // ⭐ EMPLEADOS → solo ADMIN
                        .requestMatchers("/api/users/empleados/**").hasRole("ADMIN")

                        // ⭐ Health check
                        .requestMatchers("/api/health").permitAll()

                        // ⭐ Todo lo demás requiere autenticación con JWT
                        .anyRequest().authenticated()
                )

                // REST API = Stateless
                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Proveedor de autenticación
                .authenticationProvider(authenticationProvider())

                // Filtro JWT para rutas protegidas
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // ─────────────────────────────────────────────
    // AUTHENTICATION PROVIDERS
    // ─────────────────────────────────────────────

    @Bean
    public AuthenticationManager authManager(UserDetailsService userDetailsService,
                                             PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
