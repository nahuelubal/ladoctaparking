package ar.edu.utn.frc.tup.ps.coreservice.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "pagos_abonos")
public class PagoAbono {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "abono_id", nullable = false)
    private AbonoMensual abono;

    @Column(nullable = false)
    private Double monto;

    @Column(nullable = false)
    private String metodoPago; // EJ: MERCADO_PAGO, TARJETA, TRANSFERENCIA

    @Column(nullable = false)
    private LocalDateTime fechaPago = LocalDateTime.now();

    @Column(length = 100)
    private String referencia; // ID transacción, etc.
}
