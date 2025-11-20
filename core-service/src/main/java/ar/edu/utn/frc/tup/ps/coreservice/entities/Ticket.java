package ar.edu.utn.frc.tup.ps.coreservice.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "tickets")
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_unico", nullable = false, unique = true)
    private String codigoUnico;

    @Column(nullable = false)
    private String patente;

    @ManyToOne
    @JoinColumn(name = "tipo_vehiculo_id")
    private TipoVehiculo tipoVehiculo;

    @ManyToOne
    @JoinColumn(name = "espacio_id")
    private Espacio espacio;

    @ManyToOne
    @JoinColumn(name = "tarifa_id")
    private Tarifa tarifaUsada;

    @Column(name = "hora_entrada", nullable = false)
    private LocalDateTime horaEntrada;

    @Column(name = "hora_salida")
    private LocalDateTime horaSalida;

    @Column(name = "monto_total")
    private BigDecimal montoTotal;

    @Enumerated(EnumType.STRING)
    private EstadoTicket estado = EstadoTicket.ACTIVO;
    @Column(name = "usuario_id")
    private Long usuarioId;
    @Column(name = "es_reserva")
    private Boolean esReserva = false;


}
