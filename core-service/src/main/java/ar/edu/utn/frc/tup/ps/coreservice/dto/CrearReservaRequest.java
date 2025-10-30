package ar.edu.utn.frc.tup.ps.coreservice.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CrearReservaRequest {

    private Long usuarioId;
    private Long espacioId;
    private Long tipoVehiculoId;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
}
