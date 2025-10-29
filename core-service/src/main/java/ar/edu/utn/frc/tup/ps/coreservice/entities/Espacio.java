package ar.edu.utn.frc.tup.ps.coreservice.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "espacios")
public class Espacio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String codigo;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoEspacio estado;
    @ManyToOne
    @JoinColumn(name = "tipo_vehiculo_id")
    private TipoVehiculo tipoVehiculo;

    public enum EstadoEspacio {
        LIBRE, OCUPADO, RESERVADO, MANTENIMIENTO
    }
}
