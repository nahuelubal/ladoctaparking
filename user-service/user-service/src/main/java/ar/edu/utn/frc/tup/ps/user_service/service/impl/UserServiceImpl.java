package ar.edu.utn.frc.tup.ps.user_service.service.impl;

import ar.edu.utn.frc.tup.ps.user_service.configs.EmailAlreadyRegisteredException;
import ar.edu.utn.frc.tup.ps.user_service.dto.*;
import ar.edu.utn.frc.tup.ps.user_service.entities.PasswordResetToken;
import ar.edu.utn.frc.tup.ps.user_service.entities.Role;
import ar.edu.utn.frc.tup.ps.user_service.entities.User;
import ar.edu.utn.frc.tup.ps.user_service.repository.PasswordResetTokenRepository;
import ar.edu.utn.frc.tup.ps.user_service.repository.RoleRepository;
import ar.edu.utn.frc.tup.ps.user_service.repository.UserRepository;
import ar.edu.utn.frc.tup.ps.user_service.service.EmailService;
import ar.edu.utn.frc.tup.ps.user_service.service.NotificacionClient;
import ar.edu.utn.frc.tup.ps.user_service.service.UserService;
import ar.edu.utn.frc.tup.ps.user_service.utils.UserEmailTemplateUtil;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailService emailService;
    private final NotificacionClient notificacionClient;

    // ***********************************************
    // NUEVA CONFIG — ACA SE INYECTA LA URL DEL FRONT
    // ***********************************************
    @Value("${frontend.url}")
    private String frontUrl;

    // ============================================================
    // ✨ CREAR CLIENTE
    // ============================================================
    @Override
    public UserDto crearCliente(ClienteRegisterRequest userDto) {

        if (userRepository.existsByEmail(userDto.getEmail())) {
            throw new EmailAlreadyRegisteredException(userDto.getEmail());
        }

        Role clienteRole = roleRepository.findByNombre("CLIENTE")
                .orElseThrow(() -> new RuntimeException("Rol CLIENTE no encontrado"));

        User user = User.builder()
                .nombre(userDto.getNombre())
                .email(userDto.getEmail())
                .password(passwordEncoder.encode(userDto.getPassword()))
                .rol(clienteRole)
                .activo(true)
                .build();

        User saved = userRepository.save(user);

        // ✉ EMAIL BONITO
        String contenido = """
            <p>Hola <b>%s</b>,</p>
            <p>Tu cuenta fue creada con éxito.</p>
            <p>Ya podés comenzar a realizar reservas, abonos y gestionar tu estacionamiento.</p>
        """.formatted(saved.getNombre());

        String html = UserEmailTemplateUtil.plantilla(
                "🎉 Bienvenido/a a LaDoctaParking",
                "Tu cuenta se registró correctamente.",
                contenido
        );

        emailService.sendEmail(saved.getEmail(), "🎉 Bienvenido/a a LaDoctaParking", html);

        // 🔔 NOTIFICACIÓN A CORE-SERVICE
        NotificacionCreateDTO noti = NotificacionCreateDTO.builder()
                .destinatario(saved.getEmail())
                .asunto("🎉 Nuevo registro")
                .cuerpo("El usuario " + saved.getNombre() + " se registró correctamente.")
                .tipo("USUARIO_REGISTRO")
                .usuarioId(saved.getId())
                .enviarAhora(true)
                .build();

        notificacionClient.crear(noti);

        return toDto(saved);
    }


    // ============================================================
    // ✨ CREAR EMPLEADO
    // ============================================================
    @Override
    public UserDto crearEmpleado(ClienteRegisterRequest userDto) {

        if (userRepository.existsByEmail(userDto.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }

        Role empleadoRole = roleRepository.findByNombre("OPERADOR")
                .orElseThrow(() -> new RuntimeException("Rol OPERADOR no encontrado"));

        User user = User.builder()
                .nombre(userDto.getNombre())
                .email(userDto.getEmail())
                .password(passwordEncoder.encode(userDto.getPassword()))
                .rol(empleadoRole)
                .activo(true)
                .build();

        User saved = userRepository.save(user);

        // ✉ EMAIL BONITO
        String contenido = """
            <p>Hola <b>%s</b>,</p>
            <p>Tu cuenta de OPERADOR fue creada exitosamente.</p>
            <p>Ya podés gestionar tickets, reservas y abonos.</p>
        """.formatted(saved.getNombre());

        String html = UserEmailTemplateUtil.plantilla(
                "👋 Bienvenido al equipo de LaDoctaParking",
                "Tu acceso de operador ya está habilitado.",
                contenido
        );

        emailService.sendEmail(saved.getEmail(), "Bienvenido al equipo", html);

        // 🔔 NOTIFICACIÓN A CORE-SERVICE
        NotificacionCreateDTO noti = NotificacionCreateDTO.builder()
                .destinatario(saved.getEmail())
                .asunto("👤 Nuevo empleado registrado")
                .cuerpo("El empleado " + saved.getNombre() + " fue registrado correctamente.")
                .tipo("USUARIO_REGISTRO_EMPLEADO")
                .usuarioId(saved.getId())
                .enviarAhora(true)
                .build();

        notificacionClient.crear(noti);

        return toDto(saved);
    }


    // ============================================================
    // DTO helper
    // ============================================================
    private UserDto toDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .nombre(user.getNombre())
                .email(user.getEmail())
                .rol(user.getRol().getNombre())
                .build();
    }


    // ============================================================
    // LISTADOS
    // ============================================================
    @Override
    public List<UserDto> getAllClientesActivos() {
        return userRepository.findAllByRolNombreAndActivoTrue("CLIENTE")
                .stream().map(this::toDto).toList();
    }

    @Override
    public List<UserDto> getAllEmpleadosActivos() {
        return userRepository.findAllByRolNombreAndActivoTrue("OPERADOR")
                .stream().map(this::toDto).toList();
    }


    // ============================================================
    // EDITAR DATOS USUARIO
    // ============================================================
    @Override
    public UserDto editarUsuario(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        user.setNombre(request.getNombre());
        user.setEmail(request.getEmail());

        User saved = userRepository.save(user);
        return toDto(saved);
    }

    @Override
    public void editarPassword(Long id, UpdatePasswordRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (request.getPassword() == null || request.getPassword().isEmpty()) {
            throw new RuntimeException("La contraseña no puede estar vacía");
        }

        user.setPassword(passwordEncoder.encode(request.getPassword()));
        userRepository.save(user);
    }


    // ============================================================
    // BAJA LÓGICA
    // ============================================================
    @Override
    public void bajaLogica(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        user.setActivo(false);
        userRepository.save(user);
    }


    @Override
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }


    // ============================================================
    // 🔐 RECUPERAR CONTRASEÑA — CREA TOKEN Y MANDA EMAIL
    // ============================================================
    @Override
    public void solicitarResetPassword(String email) {

        Optional<User> optUser = userRepository.findByEmail(email);
        if (optUser.isEmpty()) return;

        User user = optUser.get();

        String token = java.util.UUID.randomUUID().toString();

        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(token)
                .user(user)
                .expiration(LocalDateTime.now().plusHours(1))
                .used(false)
                .build();

        passwordResetTokenRepository.save(resetToken);

        // 🔸 ACA SE USA LA URL CONFIGURADA EN application.yml
        String link = frontUrl + "/reset-password?token=" + token;

        // ✉ email con template profesional
        String contenido = """
            <p>Hola <b>%s</b>,</p>
            <p>Solicitaste restablecer tu contraseña.</p>
            <p>Hacé clic en el siguiente botón para continuar:</p>

            <p style="text-align:center;">
                <a href="%s"
                   style="background:#1565c0; color:white; padding:10px 18px;
                          text-decoration:none; border-radius:6px;">
                   Restablecer contraseña
                </a>
            </p>

            <p>Si no solicitaste esto, ignorá este mensaje.</p>
        """.formatted(user.getNombre(), link);

        String html = UserEmailTemplateUtil.plantilla(
                "🔐 Recuperación de contraseña",
                "Te ayudamos a recuperar el acceso a tu cuenta.",
                contenido
        );

        emailService.sendEmail(user.getEmail(), "🔐 Recuperación de contraseña", html);
    }


    // ============================================================
    // 🔐 RESETEAR CONTRASEÑA — VALIDA TOKEN + ACTUALIZA PASSWORD
    // ============================================================
    @Override
    public void resetearPassword(ResetPasswordRequest request) {

        PasswordResetToken resetToken = passwordResetTokenRepository
                .findByToken(request.getToken())
                .orElseThrow(() -> new RuntimeException("Token inválido"));

        if (resetToken.isUsed()) {
            throw new RuntimeException("El token ya fue utilizado");
        }

        if (resetToken.getExpiration().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("El token ha expirado");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);
    }
}
