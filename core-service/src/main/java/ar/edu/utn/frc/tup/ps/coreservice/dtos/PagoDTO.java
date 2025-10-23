package ar.edu.utn.frc.tup.ps.coreservice.Dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PagoDTO {
    private Long id;
    private Long ticketId;
    private String metodoPagoNombre;
    private BigDecimal monto;
    private LocalDateTime fechaPago;
    private String estado;
    private String qrUrl;
}
