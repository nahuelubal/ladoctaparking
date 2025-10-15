package ar.edu.utn.frc.tup.ps.user_service.controller;

import ar.edu.utn.frc.tup.ps.user_service.dto.ClienteRegisterRequest;
import ar.edu.utn.frc.tup.ps.user_service.dto.UpdatePasswordRequest;
import ar.edu.utn.frc.tup.ps.user_service.dto.UpdateUserRequest;
import ar.edu.utn.frc.tup.ps.user_service.dto.UserDto;
import ar.edu.utn.frc.tup.ps.user_service.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/clientes")
    public ResponseEntity<UserDto> registrarCliente(@Valid @RequestBody ClienteRegisterRequest clienteRegisterRequest) {
        UserDto nuevoCliente = userService.crearCliente(clienteRegisterRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoCliente);
    }

    @PostMapping("/empleados")
    public ResponseEntity<UserDto> registrarEmpleado(@Valid @RequestBody ClienteRegisterRequest empleadoRegisterRequest,
                                                     @RequestHeader("X-User-Role") String role) {
        if (!"ADMIN".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        UserDto nuevoEmpleado = userService.crearEmpleado(empleadoRegisterRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoEmpleado);
    }
    @GetMapping("/clientes")
    public List<UserDto> getClientesActivos() {
        return userService.getAllClientesActivos();
    }

    @GetMapping("/empleados")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserDto> getEmpleadosActivos() {
        return userService.getAllEmpleadosActivos();
    }

    @PutMapping("/cliente/actualizar")

    public ResponseEntity<UserDto>  editarCliente(@RequestHeader("X-User-Id") Long userId,
                                 @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(userService.editarUsuario(userId, request));
    }
    @PutMapping("/cliente/password")

    public ResponseEntity<Void>  editarPassword(@RequestHeader("X-User-Id") Long userId,
                                 @RequestBody UpdatePasswordRequest request) {
        userService.editarPassword(userId, request);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/empleados/{id}")
    public UserDto editarEmpleado(@PathVariable Long id,
                                  @RequestBody UpdateUserRequest request) {
        return userService.editarUsuario(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> bajaUsuario(
            @PathVariable Long id,
            @RequestHeader("X-User-Role") String role
    ) {
        if (!"ADMIN".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        userService.bajaLogica(id);
        return ResponseEntity.noContent().build();
    }

}

