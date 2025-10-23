package ar.edu.utn.frc.tup.ps.coreservice.Dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PagoCreacionDTO {
    private Long ticketId;
    private Long metodoPagoId;
    private BigDecimal monto;
}
