package ar.edu.utn.frc.tup.ps.user_service.configs;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class EmailAlreadyRegisteredException  extends RuntimeException{
    public EmailAlreadyRegisteredException(String email) {
        super("Ya existe una cuenta registrada con el email: " + email);
    }
}
