package ar.edu.utn.frc.tup.ps.user_service.repository;

import ar.edu.utn.frc.tup.ps.user_service.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {
}
