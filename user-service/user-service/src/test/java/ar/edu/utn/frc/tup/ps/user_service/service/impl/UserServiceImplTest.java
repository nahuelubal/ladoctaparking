package ar.edu.utn.frc.tup.ps.user_service.service.impl;

import ar.edu.utn.frc.tup.ps.user_service.dto.ClienteRegisterRequest;
import ar.edu.utn.frc.tup.ps.user_service.dto.UpdateUserRequest;
import ar.edu.utn.frc.tup.ps.user_service.dto.UserDto;
import ar.edu.utn.frc.tup.ps.user_service.entities.Role;
import ar.edu.utn.frc.tup.ps.user_service.entities.User;
import ar.edu.utn.frc.tup.ps.user_service.repository.RoleRepository;
import ar.edu.utn.frc.tup.ps.user_service.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // --------------------------
    // CREAR CLIENTE
    // --------------------------
    @Test
    void crearCliente_exitoso() {
        ClienteRegisterRequest request = new ClienteRegisterRequest("Juan", "juan@test.com", "1234");
        Role clienteRole = new Role(1, "CLIENTE");

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(roleRepository.findByNombre("CLIENTE")).thenReturn(Optional.of(clienteRole));
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encoded123");
        User savedUser = User.builder()
                .id(1).nombre("Juan").email("juan@test.com").password("encoded123")
                .rol(clienteRole).activo(true).build();
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        UserDto result = userService.crearCliente(request);

        assertNotNull(result);
        assertEquals("Juan", result.getNombre());
        assertEquals("CLIENTE", result.getRol());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void crearCliente_emailDuplicado_lanzaExcepcion() {
        ClienteRegisterRequest request = new ClienteRegisterRequest("Juan", "juan@test.com", "1234");
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> userService.crearCliente(request));
        assertEquals("El email ya está registrado", ex.getMessage());

        verify(userRepository, never()).save(any());
    }

    @Test
    void crearCliente_sinRolCliente_lanzaExcepcion() {
        ClienteRegisterRequest request = new ClienteRegisterRequest("Juan", "juan@test.com", "1234");
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(roleRepository.findByNombre("CLIENTE")).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> userService.crearCliente(request));
        assertEquals("Rol CLIENTE no encontrado", ex.getMessage());
    }

    // --------------------------
    // CREAR EMPLEADO
    // --------------------------
    @Test
    void crearEmpleado_exitoso() {
        ClienteRegisterRequest request = new ClienteRegisterRequest("Ana", "ana@test.com", "pass");
        Role empleadoRole = new Role(2, "OPERADOR");

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(roleRepository.findByNombre("OPERADOR")).thenReturn(Optional.of(empleadoRole));
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encodedPass");
        User savedUser = User.builder()
                .id(2).nombre("Ana").email("ana@test.com").password("encodedPass")
                .rol(empleadoRole).activo(true).build();
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        UserDto result = userService.crearEmpleado(request);

        assertNotNull(result);
        assertEquals("Ana", result.getNombre());
        assertEquals("OPERADOR", result.getRol());
    }

    @Test
    void crearEmpleado_emailDuplicado_lanzaExcepcion() {
        ClienteRegisterRequest request = new ClienteRegisterRequest("Ana", "ana@test.com", "pass");
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> userService.crearEmpleado(request));
        assertEquals("El email ya está registrado", ex.getMessage());

        verify(userRepository, never()).save(any());
    }

    @Test
    void crearEmpleado_sinRolOperador_lanzaExcepcion() {
        ClienteRegisterRequest request = new ClienteRegisterRequest("Ana", "ana@test.com", "pass");
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(roleRepository.findByNombre("OPERADOR")).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> userService.crearEmpleado(request));
        assertEquals("Rol OPERADOR no encontrado", ex.getMessage());
    }

    // --------------------------
    // GET CLIENTES / EMPLEADOS ACTIVOS
    // --------------------------
    @Test
    void getAllClientesActivos_devuelveLista() {
        Role role = new Role(1, "CLIENTE");
        User user = User.builder().id(1).nombre("Pedro").email("pedro@test.com").rol(role).activo(true).build();
        when(userRepository.findAllByRolNombreAndActivoTrue("CLIENTE")).thenReturn(List.of(user));

        List<UserDto> clientes = userService.getAllClientesActivos();

        assertEquals(1, clientes.size());
        assertEquals("Pedro", clientes.get(0).getNombre());
    }

    @Test
    void getAllEmpleadosActivos_devuelveLista() {
        Role role = new Role(2, "OPERADOR");
        User user = User.builder().id(2).nombre("Sofia").email("sofia@test.com").rol(role).activo(true).build();
        when(userRepository.findAllByRolNombreAndActivoTrue("OPERADOR")).thenReturn(List.of(user));

        List<UserDto> empleados = userService.getAllEmpleadosActivos();

        assertEquals(1, empleados.size());
        assertEquals("Sofia", empleados.get(0).getNombre());
    }

    @Test
    void getAllClientesActivos_listaVacia() {
        when(userRepository.findAllByRolNombreAndActivoTrue("CLIENTE")).thenReturn(List.of());

        List<UserDto> clientes = userService.getAllClientesActivos();

        assertTrue(clientes.isEmpty());
    }

    // --------------------------
    // EDITAR USUARIO
    // --------------------------
    @Test
    void editarUsuario_exitoso() {
        UpdateUserRequest request = new UpdateUserRequest("Ana", "ana@test.com");
        User user = User.builder()
                .id(1).nombre("Viejo").email("viejo@test.com").password("oldPass")
                .rol(new Role(1, "CLIENTE")).activo(true).build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("pass")).thenReturn("encodedPass");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserDto result = userService.editarUsuario(1L, request);

        assertEquals("Ana", result.getNombre());
        assertEquals("ana@test.com", result.getEmail());
    }

    @Test
    void editarUsuario_usuarioNoExiste_lanzaExcepcion() {
        UpdateUserRequest request = new UpdateUserRequest("Ana", "ana@test.com");
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> userService.editarUsuario(99L, request));
        assertEquals("Usuario no encontrado", ex.getMessage());
    }

    // --------------------------
    // BAJA LÓGICA
    // --------------------------
    @Test
    void bajaLogica_exitoso() {
        User user = User.builder().id(1).nombre("Carlos").email("carlos@test.com")
                .rol(new Role(1, "CLIENTE")).activo(true).build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.bajaLogica(1L);

        assertFalse(user.getActivo());
        verify(userRepository).save(user);
    }

    @Test
    void bajaLogica_usuarioNoExiste_lanzaExcepcion() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> userService.bajaLogica(99L));
        assertEquals("Usuario no encontrado", ex.getMessage());
    }
}
