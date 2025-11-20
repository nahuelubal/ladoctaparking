package ar.edu.utn.frc.tup.ps.coreservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
public class IngresosAnualesResponse {
    private List<IngresoItemAnualDTO> items;
    private BigDecimal totalGeneral;
}

