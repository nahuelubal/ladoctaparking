package ar.edu.utn.frc.tup.ps.coreservice.dto.reportes;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data @AllArgsConstructor @NoArgsConstructor
public class TrazabilidadTicketDTO {
    private TicketResumen ticket;
    private List<PagoResumen> pagos;
    private EspacioResumen espacio;
    private TipoVehiculoResumen tipoVehiculo;
    private ReservaResumen reserva; // puede ser null

    @Data @AllArgsConstructor @NoArgsConstructor
    public static class TicketResumen {
        private Long id;
        private String patente;
        private LocalDateTime horaEntrada;
        private LocalDateTime horaSalida;
        private String estado; // ACTIVO/FINALIZADO/CANCELADO
        private BigDecimal montoCalculado;
    }
    @Data @AllArgsConstructor @NoArgsConstructor
    public static class PagoResumen {
        private Long id;
        private BigDecimal monto;
        private LocalDateTime fechaPago;
        private String metodo; // MP/EFECTIVO/etc.
        private String estado; // APROBADO/PENDIENTE
    }
    @Data @AllArgsConstructor @NoArgsConstructor
    public static class EspacioResumen {
        private Long id;
        private String codigo;
        private String estado; // LIBRE/OCUPADO/RESERVADO
    }
    @Data @AllArgsConstructor @NoArgsConstructor
    public static class TipoVehiculoResumen {
        private Long id;
        private String descripcion;
    }
    @Data @AllArgsConstructor @NoArgsConstructor
    public static class ReservaResumen {
        private Long id;
        private LocalDateTime fechaInicio;
        private LocalDateTime fechaFin;
        private String estado; // CONFIRMADA/CANCELADA/etc.
    }
}
