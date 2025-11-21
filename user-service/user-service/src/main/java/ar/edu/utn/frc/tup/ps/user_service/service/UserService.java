package ar.edu.utn.frc.tup.ps.user_service.service;

import ar.edu.utn.frc.tup.ps.user_service.dto.ClienteRegisterRequest;
import ar.edu.utn.frc.tup.ps.user_service.dto.UpdatePasswordRequest;
import ar.edu.utn.frc.tup.ps.user_service.dto.UpdateUserRequest;
import ar.edu.utn.frc.tup.ps.user_service.dto.UserDto;
import ar.edu.utn.frc.tup.ps.user_service.entities.User;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public interface UserService {
    UserDto crearCliente(ClienteRegisterRequest userDto);
    UserDto crearEmpleado(ClienteRegisterRequest userDto);

    List<UserDto> getAllClientesActivos();

    List<UserDto> getAllEmpleadosActivos();

    UserDto editarUsuario(Long id, UpdateUserRequest request);
    void editarPassword(Long id, UpdatePasswordRequest request);

    void bajaLogica(Long id);
    Optional<User> findById(Long id);
    void solicitarResetPassword(String email);
    void resetearPassword(String token, String newPassword);
}
