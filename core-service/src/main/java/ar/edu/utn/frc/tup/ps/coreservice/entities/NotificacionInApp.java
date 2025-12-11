package ar.edu.utn.frc.tup.ps.coreservice.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "notificaciones_inapp")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificacionInApp {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // dueño de la notificación
    @Column(nullable = false)
    private Long usuarioId;

    // CLIENTE / EMPLEADO / ADMIN
    @Column(nullable = false, length = 20)
    private String rol;

    @Column(nullable = false, length = 255)
    private String mensaje;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(nullable = false)
    private boolean leida;
}
