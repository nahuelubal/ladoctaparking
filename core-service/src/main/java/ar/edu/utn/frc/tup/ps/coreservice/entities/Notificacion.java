package ar.edu.utn.frc.tup.ps.coreservice.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name = "notificaciones")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Notificacion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false) private String canal;       // "EMAIL"
    @Column(nullable = false) private String destinatario; // email
    @Column(nullable = false) private String asunto;
    @Lob @Column(nullable = false) private String cuerpo;  // puede ser HTML
    @Column(nullable = false) private String tipo;         // GENERICA / ABONO_VENCE / etc
    @Column(nullable = false) private String estado;       // PENDIENTE / ENVIADA / FALLIDA

    private Long usuarioId;                                // opcional
    private LocalDateTime creadoEn;
    private LocalDateTime enviadoEn;
    private String error;                                  // si FALLIDA
}
