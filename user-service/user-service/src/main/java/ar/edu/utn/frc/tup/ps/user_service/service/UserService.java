package ar.edu.utn.frc.tup.ps.user_service.service;

import ar.edu.utn.frc.tup.ps.user_service.Dtos.UserDto;
import org.springframework.stereotype.Service;

@Service
public interface UserService {
    UserDto crearCliente(UserDto userDto);
    UserDto crearEmpleado(UserDto userDto);
}
