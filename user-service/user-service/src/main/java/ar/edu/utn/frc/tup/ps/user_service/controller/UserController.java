package ar.edu.utn.frc.tup.ps.user_service.controller;

import ar.edu.utn.frc.tup.ps.user_service.dto.ClienteRegisterRequest;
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
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDto> registrarEmpleado(@Valid @RequestBody ClienteRegisterRequest empleadoRegisterRequest) {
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

    @PutMapping("/clientes/{id}")

    public UserDto editarCliente(@PathVariable Long id,
                                 @RequestBody ClienteRegisterRequest request) {
        return userService.editarUsuario(id, request);
    }

    @PutMapping("/empleados/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserDto editarEmpleado(@PathVariable Long id,
                                  @RequestBody ClienteRegisterRequest request) {
        return userService.editarUsuario(id, request);
    }

    @DeleteMapping("/clientes/{id}")
    public ResponseEntity<Void> bajaCliente(@PathVariable Long id) {
        userService.bajaLogica(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/empleados/{id}")
    public ResponseEntity<Void> bajaEmpleado(@PathVariable Long id) {
        userService.bajaLogica(id);
        return ResponseEntity.noContent().build();
    }

}

