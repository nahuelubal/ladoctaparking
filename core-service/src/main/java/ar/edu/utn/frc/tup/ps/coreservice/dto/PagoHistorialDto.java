package ar.edu.utn.frc.tup.ps.coreservice.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PagoHistorialDto {
    private Long id;

    private LocalDateTime fechaPago;
    private BigDecimal monto;
    private String estado;
    private String metodoPago;


    private Long ticketId;
    private String ticketCodigo;
    private String patente;


    private Long abonoId;
    private String abonoMes;
}
