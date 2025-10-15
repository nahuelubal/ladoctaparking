package ar.edu.utn.frc.tup.ps.coreservice.Dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehiculoDTO {
    private Long id;
    private String patente;
    private Long tipoVehiculoId;
    private Long usuarioId;
}
