package ar.edu.utn.frc.tup.ps.coreservice.entities;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tarifas")
public class Tarifa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tipo_vehiculo_id")
    private TipoVehiculo tipoVehiculo;

    @Column(name = "monto_por_hora", nullable = false)
    private BigDecimal montoPorHora;

    @Column(name = "monto_por_dia")
    private BigDecimal montoPorDia;

    @Column(name = "monto_mensual")
    private BigDecimal montoMensual;

    @Column(nullable = false)
    private boolean activo = true;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDateTime fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDateTime fechaFin;
}
