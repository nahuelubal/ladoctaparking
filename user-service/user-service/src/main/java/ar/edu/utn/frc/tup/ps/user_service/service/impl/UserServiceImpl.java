package ar.edu.utn.frc.tup.ps.user_service.service.impl;

import ar.edu.utn.frc.tup.ps.user_service.Dtos.UserDto;
import ar.edu.utn.frc.tup.ps.user_service.entities.Role;
import ar.edu.utn.frc.tup.ps.user_service.entities.User;
import ar.edu.utn.frc.tup.ps.user_service.repository.RoleRepository;
import ar.edu.utn.frc.tup.ps.user_service.repository.UserRepository;
import ar.edu.utn.frc.tup.ps.user_service.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
    private UserRepository userRepository;
    private  RoleRepository roleRepository;
    private PasswordEncoder passwordEncoder;

    @Override
    public UserDto crearCliente(UserDto userDto) {
        if (userRepository.existsByEmail(userDto.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }

        Role clienteRole = roleRepository.findByNombre("CLIENTE")
                .orElseThrow(() -> new RuntimeException("Rol CLIENTE no encontrado"));

        User user = User.builder()
                .nombre(userDto.getNombre())
                .email(userDto.getEmail())
                .password(passwordEncoder.encode("123456")) // temporal
                .rol(clienteRole)
                .activo(true)
                .build();

        User saved = userRepository.save(user);
        return toDto(saved);
    }

    @Override
    public UserDto crearEmpleado(UserDto userDto) {
        if (userRepository.existsByEmail(userDto.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }

        Role empleadoRole = roleRepository.findByNombre("OPERADOR")
                .orElseThrow(() -> new RuntimeException("Rol OPERADOR no encontrado"));

        User user = User.builder()
                .nombre(userDto.getNombre())
                .email(userDto.getEmail())
                .password(passwordEncoder.encode("temporal123"))
                .rol(empleadoRole)
                .activo(true)
                .build();

        User saved = userRepository.save(user);
        return toDto(saved);
    }

    private UserDto toDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .nombre(user.getNombre())
                .email(user.getEmail())
                .rol(user.getRol().getNombre())
                .activo(user.getActivo())
                .build();
    }
}
