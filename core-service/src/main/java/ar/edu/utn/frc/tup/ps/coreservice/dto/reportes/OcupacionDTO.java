package ar.edu.utn.frc.tup.ps.coreservice.dto.reportes;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OcupacionDTO {
    private Integer capacidadTotal;
    private Integer ocupados;
    private Integer libres;
    private Double porcentaje;
    private List<OcupacionDiariaDTO> ocupacionDiaria; // opcional para gráficos
}
