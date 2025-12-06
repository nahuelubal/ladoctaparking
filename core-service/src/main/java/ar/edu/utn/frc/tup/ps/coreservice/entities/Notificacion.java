package ar.edu.utn.frc.tup.ps.coreservice.entities;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notificaciones")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String canal;        // EMAIL

    @Column(nullable = false)
    private String destinatario; // email

    @Column(nullable = false)
    private String asunto;

    @Lob
    @Column(columnDefinition = "LONGTEXT", nullable = false)
    private String cuerpo;       // HTML grande

    @Column(nullable = false)
    private String tipo;

    @Column(nullable = false)
    private String estado;

    private Long usuarioId;

    private LocalDateTime creadoEn;
    private LocalDateTime enviadoEn;
    private String error;
}
