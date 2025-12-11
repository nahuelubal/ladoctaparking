package ar.edu.utn.frc.tup.ps.coreservice.dto.reportes;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AbonoItemDTO {
    private Long id;
    private String nombre;
    private String email;
    private LocalDate fechaFin;
    private String estado;      // ACTIVO / VENCIDO / PENDIENTE
}
