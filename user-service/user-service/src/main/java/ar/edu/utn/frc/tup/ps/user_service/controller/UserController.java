package ar.edu.utn.frc.tup.ps.user_service.controller;

import ar.edu.utn.frc.tup.ps.user_service.Dtos.UserDto;
import ar.edu.utn.frc.tup.ps.user_service.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/ping")
    public String pong() {
        return "pong";
    }

    @PostMapping("/clientes")
    public ResponseEntity<UserDto> registrarCliente(@Valid @RequestBody UserDto userDto) {
        UserDto nuevoCliente = userService.crearCliente(userDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoCliente);
    }

    @PostMapping("/empleados")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDto> registrarEmpleado(@Valid @RequestBody UserDto userDto) {
        UserDto nuevoEmpleado = userService.crearEmpleado(userDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoEmpleado);
    }
}

