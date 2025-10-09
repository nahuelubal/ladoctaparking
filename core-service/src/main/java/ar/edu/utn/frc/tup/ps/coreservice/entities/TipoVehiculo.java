package ar.edu.utn.frc.tup.ps.coreservice.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "tipo_vehiculos")
public class TipoVehiculo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nombre;

}