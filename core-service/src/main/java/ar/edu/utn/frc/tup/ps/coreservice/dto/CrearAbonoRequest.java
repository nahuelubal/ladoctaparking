package ar.edu.utn.frc.tup.ps.coreservice.dto;

import lombok.Data;

@Data
public class CrearAbonoRequest {
    private Long usuarioId;
    private Long espacioId;
    private Long tipoVehiculoId;
    private Long tarifaId;
    private String metodoPago; // opcional
}
