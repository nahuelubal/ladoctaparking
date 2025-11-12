package ar.edu.utn.frc.tup.ps.coreservice.dto.reportes;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AbonoEstadoDTO {
    private Long total;
    private List<AbonoItemDTO> items;
}
