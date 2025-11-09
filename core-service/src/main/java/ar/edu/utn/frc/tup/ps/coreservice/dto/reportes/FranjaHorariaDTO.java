package ar.edu.utn.frc.tup.ps.coreservice.dto.reportes;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FranjaHorariaDTO {
    private LocalDateTime desde;  // inicio bucket
    private LocalDateTime hasta;  // fin bucket
    private Integer ocupacionMax;
    private Double  ocupacionPromedio; // promedio sobre el rango
}
