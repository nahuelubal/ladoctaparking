package ar.edu.utn.frc.tup.ps.coreservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// TicketDTO.java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketEntradaDto {
    private Long id;
    private String codigoUnico;
    private String patente;
    private String tipoVehiculo;
    private String espacioCodigo;
    private LocalDateTime horaEntrada;
    private String estado;
    private BigDecimal montoPorHora;
    private Long usuarioId;
    private LocalDateTime horaSalida;
    private BigDecimal montoTotal;
    private boolean esReserva;

}






