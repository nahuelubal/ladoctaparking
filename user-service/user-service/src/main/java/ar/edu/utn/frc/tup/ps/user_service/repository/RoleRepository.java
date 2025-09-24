package ar.edu.utn.frc.tup.ps.user_service.repository;

import ar.edu.utn.frc.tup.ps.user_service.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Integer> {

    Optional<Role> findByNombre(String nombre);
}
