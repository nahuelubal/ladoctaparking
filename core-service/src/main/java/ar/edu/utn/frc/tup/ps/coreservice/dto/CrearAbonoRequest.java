package ar.edu.utn.frc.tup.ps.coreservice.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class CrearAbonoRequest {
    private Long usuarioId;
    private Long espacioId;
    private Long tipoVehiculoId;
    private String patente;
    private Long tarifaId;
    private String metodoPago;
    private LocalDate fechaInicio;
}
