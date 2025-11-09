package ar.edu.utn.frc.tup.ps.coreservice.dto.reportes;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class IngresoItemDTO {
    private String periodo;       // "2025-11-01" o "2025-11" o "2025"
    private BigDecimal total;
    private Long cantidad;
}
