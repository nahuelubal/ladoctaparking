package ar.edu.utn.frc.tup.ps.user_service.service;

import ar.edu.utn.frc.tup.ps.user_service.dto.ClienteRegisterRequest;
import ar.edu.utn.frc.tup.ps.user_service.dto.UserDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface UserService {
    UserDto crearCliente(ClienteRegisterRequest userDto);
    UserDto crearEmpleado(ClienteRegisterRequest userDto);

    List<UserDto> getAllClientesActivos();

    List<UserDto> getAllEmpleadosActivos();

    UserDto editarUsuario(Long id, ClienteRegisterRequest request);

    void bajaLogica(Long id);
}
