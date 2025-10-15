package ar.edu.utn.frc.tup.ps.coreservice.Dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketCreateDTO {
    private String patente;
    private Long tipoVehiculoId;
}
