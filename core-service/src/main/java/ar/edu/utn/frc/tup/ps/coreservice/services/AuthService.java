package ar.edu.utn.frc.tup.ps.coreservice.services;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final HttpServletRequest request;

    /** Obtiene el token que vino desde Angular → Gateway → Core */
    public String getToken() {
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            return null;
        }
        return auth.substring(7);
    }

    /** Obtiene el userId ya validado por el Gateway */
    public Long getAuthenticatedUserId() {
        String id = request.getHeader("X-User-Id");

        if (id == null)
            throw new IllegalStateException("No se recibió X-User-Id desde el Gateway");

        return Long.parseLong(id);
    }
}


