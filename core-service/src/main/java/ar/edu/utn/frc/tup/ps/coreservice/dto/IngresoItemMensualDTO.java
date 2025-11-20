package ar.edu.utn.frc.tup.ps.coreservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class IngresoItemMensualDTO {
    private Integer anio;
    private Integer mes;
    private BigDecimal total;
}

