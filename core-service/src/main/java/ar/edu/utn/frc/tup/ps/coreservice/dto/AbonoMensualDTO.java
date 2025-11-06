package ar.edu.utn.frc.tup.ps.coreservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AbonoMensualDTO {
    private Long id;
    private Long usuarioId;
    private Long espacioId;
    private Long tipoVehiculoId;
    private Long tarifaId;
    private String patente;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private String estado;
    private boolean pagado;
    private String espacio;
    private BigDecimal montoMensual;
}
