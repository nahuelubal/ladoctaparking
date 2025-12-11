package ar.edu.utn.frc.tup.ps.coreservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class IngresoItemAnualDTO {
    private Integer anio;
    private BigDecimal total;
}
