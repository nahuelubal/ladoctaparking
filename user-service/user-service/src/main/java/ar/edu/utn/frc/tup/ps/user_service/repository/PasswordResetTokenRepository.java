package ar.edu.utn.frc.tup.ps.user_service.repository;
import ar.edu.utn.frc.tup.ps.user_service.entities.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasswordResetTokenRepository
        extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByToken(String token);
}
