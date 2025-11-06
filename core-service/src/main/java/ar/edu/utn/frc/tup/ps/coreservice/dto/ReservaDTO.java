package ar.edu.utn.frc.tup.ps.coreservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
public class ReservaDTO {

    private Long id;
    private Long usuarioId;
    private Long espacioId;
    private Long tipoVehiculoId;
    private String estado;
    private String patente;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime fechaInicio;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime fechaFin;
}
