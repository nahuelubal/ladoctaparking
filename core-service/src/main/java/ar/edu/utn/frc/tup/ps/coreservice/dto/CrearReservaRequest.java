package ar.edu.utn.frc.tup.ps.coreservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CrearReservaRequest {

    private Long usuarioId;
    private Long espacioId;
    private Long tipoVehiculoId;
    private String patente;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime fechaInicio;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime fechaFin;
}
