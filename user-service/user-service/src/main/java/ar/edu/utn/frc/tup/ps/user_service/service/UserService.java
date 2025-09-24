package ar.edu.utn.frc.tup.ps.user_service.service;

import ar.edu.utn.frc.tup.ps.user_service.dto.ClienteRegisterRequest;
import ar.edu.utn.frc.tup.ps.user_service.dto.UserDto;
import org.springframework.stereotype.Service;

@Service
public interface UserService {
    UserDto crearCliente(ClienteRegisterRequest userDto);
    UserDto crearEmpleado(ClienteRegisterRequest userDto);
}
