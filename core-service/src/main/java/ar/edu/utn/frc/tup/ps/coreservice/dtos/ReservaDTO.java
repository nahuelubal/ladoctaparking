package ar.edu.utn.frc.tup.ps.coreservice.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReservaDTO {
    private Long id;
    private Long usuarioId;
    private Long espacioId;
    private Long tipoVehiculoId;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private String estado;
}
