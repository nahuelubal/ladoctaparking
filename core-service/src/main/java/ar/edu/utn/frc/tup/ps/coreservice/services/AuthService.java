package ar.edu.utn.frc.tup.ps.coreservice.services;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
public class AuthService {

    public Long getAuthenticatedUserId() {
        var attributes = RequestContextHolder.getRequestAttributes();

        if (attributes == null) {
            throw new IllegalStateException("No hay contexto de request activo");
        }

        HttpServletRequest request =
                ((ServletRequestAttributes) attributes).getRequest();

        if (request == null) {
            throw new IllegalStateException("No se pudo obtener el request actual");
        }

        String id = request.getHeader("X-User-Id");

        if (id == null) {
            throw new IllegalStateException("No se recibió X-User-Id desde el Gateway");
        }

        return Long.parseLong(id);
    }
}

