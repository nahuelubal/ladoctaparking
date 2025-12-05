package ar.edu.utn.frc.tup.ps.user_service.service.impl;

import ar.edu.utn.frc.tup.ps.user_service.dto.*;
import ar.edu.utn.frc.tup.ps.user_service.entities.PasswordResetToken;
import ar.edu.utn.frc.tup.ps.user_service.entities.Role;
import ar.edu.utn.frc.tup.ps.user_service.entities.User;
import ar.edu.utn.frc.tup.ps.user_service.repository.PasswordResetTokenRepository;
import ar.edu.utn.frc.tup.ps.user_service.repository.RoleRepository;
import ar.edu.utn.frc.tup.ps.user_service.repository.UserRepository;
import ar.edu.utn.frc.tup.ps.user_service.service.EmailService;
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


import org.junit.jupiter.api.*;
import org.mockito.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private PasswordResetTokenRepository passwordResetTokenRepository;
    @Mock
    private EmailService emailService;

    @InjectMocks
    private UserServiceImpl userService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // ====================================================================
    // CREAR CLIENTE
    // ====================================================================
    @Test
    void crearCliente_ok() {
        ClienteRegisterRequest req = new ClienteRegisterRequest("Juan", "juan@test.com", "1234");
        Role rol = new Role(1, "CLIENTE");

        when(userRepository.existsByEmail(req.getEmail())).thenReturn(false);
        when(roleRepository.findByNombre("CLIENTE")).thenReturn(Optional.of(rol));
        when(passwordEncoder.encode("1234")).thenReturn("enc123");

        User saved = User.builder()
                .id(1).nombre("Juan").email("juan@test.com")
                .password("enc123").rol(rol).activo(true).build();

        when(userRepository.save(any(User.class))).thenReturn(saved);

        UserDto res = userService.crearCliente(req);

        assertEquals("Juan", res.getNombre());
        assertEquals("juan@test.com", res.getEmail());
        assertEquals("CLIENTE", res.getRol());
    }

    @Test
    void crearCliente_emailDuplicado() {
        ClienteRegisterRequest req = new ClienteRegisterRequest("Juan", "a@a.com", "1234");

        when(userRepository.existsByEmail(req.getEmail())).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.crearCliente(req));

        assertEquals("El email ya está registrado", ex.getMessage());
    }

    @Test
    void crearCliente_rolInexistente() {
        ClienteRegisterRequest req = new ClienteRegisterRequest("Juan", "a@a.com", "1234");

        when(userRepository.existsByEmail(req.getEmail())).thenReturn(false);
        when(roleRepository.findByNombre("CLIENTE")).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.crearCliente(req));

        assertEquals("Rol CLIENTE no encontrado", ex.getMessage());
    }

    // ====================================================================
    // CREAR EMPLEADO
    // ====================================================================
    @Test
    void crearEmpleado_ok() {
        ClienteRegisterRequest req = new ClienteRegisterRequest("Ana", "ana@test.com", "pass");
        Role rol = new Role(2, "OPERADOR");

        when(userRepository.existsByEmail(req.getEmail())).thenReturn(false);
        when(roleRepository.findByNombre("OPERADOR")).thenReturn(Optional.of(rol));
        when(passwordEncoder.encode("pass")).thenReturn("encPass");

        User saved = User.builder()
                .id(10).nombre("Ana").email("ana@test.com")
                .password("encPass").rol(rol).activo(true).build();

        when(userRepository.save(any(User.class))).thenReturn(saved);

        UserDto res = userService.crearEmpleado(req);

        assertEquals("Ana", res.getNombre());
        assertEquals("OPERADOR", res.getRol());
    }

    @Test
    void crearEmpleado_emailDuplicado() {
        ClienteRegisterRequest req = new ClienteRegisterRequest("Ana", "ana@test.com", "pass");

        when(userRepository.existsByEmail(req.getEmail())).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.crearEmpleado(req));

        assertEquals("El email ya está registrado", ex.getMessage());
    }

    @Test
    void crearEmpleado_rolInexistente() {
        ClienteRegisterRequest req = new ClienteRegisterRequest("Ana", "ana@test.com", "pass");

        when(userRepository.existsByEmail(req.getEmail())).thenReturn(false);
        when(roleRepository.findByNombre("OPERADOR")).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.crearEmpleado(req));

        assertEquals("Rol OPERADOR no encontrado", ex.getMessage());
    }

    // ====================================================================
    // LISTADOS
    // ====================================================================
    @Test
    void getAllClientesActivos_ok() {
        Role rol = new Role(1, "CLIENTE");

        User u = User.builder()
                .id(1).nombre("Pedro").email("p@test.com")
                .rol(rol).activo(true).build();

        when(userRepository.findAllByRolNombreAndActivoTrue("CLIENTE"))
                .thenReturn(List.of(u));

        List<UserDto> list = userService.getAllClientesActivos();

        assertEquals(1, list.size());
        assertEquals("Pedro", list.get(0).getNombre());
    }

    @Test
    void getAllEmpleadosActivos_ok() {
        Role rol = new Role(2, "OPERADOR");
        User u = User.builder()
                .id(2).nombre("Sofia").email("s@test.com")
                .rol(rol).activo(true).build();

        when(userRepository.findAllByRolNombreAndActivoTrue("OPERADOR"))
                .thenReturn(List.of(u));

        List<UserDto> list = userService.getAllEmpleadosActivos();

        assertEquals(1, list.size());
        assertEquals("Sofia", list.get(0).getNombre());
    }

    // ====================================================================
    // EDITAR USUARIO
    // ====================================================================
    @Test
    void editarUsuario_ok() {
        User user = User.builder()
                .id(1).nombre("Viejo").email("old@test.com")
                .rol(new Role(1, "CLIENTE")).activo(true).build();

        UpdateUserRequest req = new UpdateUserRequest("Nuevo", "nuevo@test.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        UserDto res = userService.editarUsuario(1L, req);

        assertEquals("Nuevo", res.getNombre());
        assertEquals("nuevo@test.com", res.getEmail());
    }

    @Test
    void editarUsuario_noExiste() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.editarUsuario(99L, new UpdateUserRequest("x", "y")));

        assertEquals("Usuario no encontrado", ex.getMessage());
    }

    // ====================================================================
    // EDITAR PASSWORD
    // ====================================================================
    @Test
    void editarPassword_ok() {
        User u = User.builder().id(1).password("old").build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(u));
        when(passwordEncoder.encode("new")).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        userService.editarPassword(1L, new UpdatePasswordRequest("new"));

        assertEquals("encoded", u.getPassword());
    }

    @Test
    void editarPassword_vacio() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(new User()));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.editarPassword(1L, new UpdatePasswordRequest("")));

        assertEquals("La contraseña no puede estar vacía", ex.getMessage());
    }

    // ====================================================================
    // BAJA LÓGICA
    // ====================================================================
    @Test
    void bajaLogica_ok() {
        User u = User.builder()
                .id(1).activo(true).build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(u));

        userService.bajaLogica(1L);

        assertFalse(u.getActivo());
        verify(userRepository).save(u);
    }

    @Test
    void bajaLogica_noExiste() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.bajaLogica(99L));

        assertEquals("Usuario no encontrado", ex.getMessage());
    }

    // ====================================================================
    // SOLICITAR RESET PASSWORD
    // ====================================================================
    @Test
    void solicitarResetPassword_ok() {

        User user = User.builder()
                .id(1).nombre("Sofi").email("sofi@test.com").build();

        when(userRepository.findByEmail("sofi@test.com"))
                .thenReturn(Optional.of(user));

        when(passwordResetTokenRepository.save(any()))
                .thenAnswer(inv -> inv.getArgument(0));

        userService.solicitarResetPassword("sofi@test.com");

        verify(passwordResetTokenRepository).save(any());
        verify(emailService).sendEmail(
                eq("sofi@test.com"),
                eq("Recuperación de contraseña"),
                anyString()
        );
    }

    @Test
    void solicitarResetPassword_usuarioNoExiste_noError() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        assertDoesNotThrow(() -> userService.solicitarResetPassword("nada@test.com"));

        verify(passwordResetTokenRepository, never()).save(any());
        verify(emailService, never()).sendEmail(anyString(), anyString(), anyString());
    }

    // ====================================================================
// RESETEAR PASSWORD
// ====================================================================
    @Test
    void resetearPassword_ok() {

        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setToken("abc");
        request.setNewPassword("new");

        User user = User.builder().id(1).build();

        PasswordResetToken token = PasswordResetToken.builder()
                .token("abc")
                .user(user)
                .expiration(LocalDateTime.now().plusHours(1))
                .used(false)
                .build();

        when(passwordResetTokenRepository.findByToken("abc"))
                .thenReturn(Optional.of(token));

        when(passwordEncoder.encode("new")).thenReturn("enc");

        userService.resetearPassword(request);

        assertEquals("enc", user.getPassword());
        assertTrue(token.isUsed());
        verify(passwordResetTokenRepository).save(token);
    }

    @Test
    void resetearPassword_tokenExpirado() {

        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setToken("abc");
        request.setNewPassword("pass");

        PasswordResetToken token = PasswordResetToken.builder()
                .token("abc")
                .expiration(LocalDateTime.now().minusMinutes(1))
                .used(false)
                .build();

        when(passwordResetTokenRepository.findByToken("abc"))
                .thenReturn(Optional.of(token));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.resetearPassword(request));

        assertEquals("El token ha expirado", ex.getMessage());
    }

    @Test
    void resetearPassword_yaUsado() {

        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setToken("abc");
        request.setNewPassword("pass");

        PasswordResetToken token = PasswordResetToken.builder()
                .token("abc")
                .expiration(LocalDateTime.now().plusHours(1))
                .used(true)
                .build();

        when(passwordResetTokenRepository.findByToken("abc"))
                .thenReturn(Optional.of(token));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.resetearPassword(request));

        assertEquals("El token ya fue utilizado", ex.getMessage());
    }

    @Test
    void resetearPassword_tokenInvalido() {

        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setToken("xxx");
        request.setNewPassword("pass");

        when(passwordResetTokenRepository.findByToken("xxx"))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.resetearPassword(request));

        assertEquals("Token inválido", ex.getMessage());
    }
}
