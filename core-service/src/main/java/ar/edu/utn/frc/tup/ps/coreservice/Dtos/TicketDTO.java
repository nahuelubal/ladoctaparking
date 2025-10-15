package ar.edu.utn.frc.tup.ps.coreservice.Dtos;

import ar.edu.utn.frc.tup.ps.coreservice.entities.Ticket;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// TicketDTO.java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketDTO {
    private Long id;
    private String codigoUnico;
    private String patente;
    private Long tipoVehiculoId;
    private Long espacioId;
    private Long tarifaId;
    private LocalDateTime horaEntrada;
    private LocalDateTime horaSalida;
    private BigDecimal montoTotal;
    private String estado;
}






