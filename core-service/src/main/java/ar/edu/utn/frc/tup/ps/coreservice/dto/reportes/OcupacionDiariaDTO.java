package ar.edu.utn.frc.tup.ps.coreservice.dto.reportes;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OcupacionDiariaDTO {
    private LocalDate fecha;
    private Integer ocupados;
    private Double porcentaje;
}
