package ar.edu.utn.frc.tup.ps.coreservice.dto;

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
    private String qrBase64;
    private String alias;
}
