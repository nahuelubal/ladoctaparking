package ar.edu.utn.frc.tup.ps.coreservice.Dtos;

import ar.edu.utn.frc.tup.ps.coreservice.entities.AbonoMensual;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AbonoMensualDTO {
    private Long id;
    private Long usuarioId;
    private Long espacioId;
    private Long tipoVehiculoId;
    private Long tarifaId;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private String estado;
}
