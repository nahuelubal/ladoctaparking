package ar.edu.utn.frc.tup.ps.user_service.repository;

import ar.edu.utn.frc.tup.ps.user_service.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findAllByRolNombreAndActivoTrue(String rolNombre);

}
