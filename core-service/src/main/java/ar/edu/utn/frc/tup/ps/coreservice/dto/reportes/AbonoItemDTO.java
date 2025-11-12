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
    private String cliente;       // nombre/apellido o email (según tengas)
    private LocalDate fechaFin;
    private String estado;        // ACTIVO / VENCIDO / PENDIENTE
}
