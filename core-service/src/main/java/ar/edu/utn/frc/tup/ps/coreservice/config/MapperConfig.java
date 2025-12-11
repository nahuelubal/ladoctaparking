package ar.edu.utn.frc.tup.ps.coreservice.config;
import ar.edu.utn.frc.tup.ps.coreservice.dto.AbonoMensualDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.ReservaDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.TicketEntradaDto;
import ar.edu.utn.frc.tup.ps.coreservice.entities.AbonoMensual;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Reserva;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Ticket;
import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MapperConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();
        mapper.getConfiguration().setSkipNullEnabled(true);

        // === Ticket → TicketEntradaDto ===
        mapper.typeMap(Ticket.class, TicketEntradaDto.class).addMappings(m -> {

            // TipoVehiculo → nombre
            m.map(src -> src.getTipoVehiculo() != null ? src.getTipoVehiculo().getNombre() : null,
                    TicketEntradaDto::setTipoVehiculo);

            // Espacio → código
            m.map(src -> src.getEspacio() != null ? src.getEspacio().getCodigo() : null,
                    TicketEntradaDto::setEspacioCodigo);

            // Tarifa usada → monto/hora
            m.map(src -> src.getTarifaUsada() != null ? src.getTarifaUsada().getMontoPorHora() : null,
                    TicketEntradaDto::setMontoPorHora);

            // ⚠️ esReserva ahora es Boolean → asegurar no-null
            m.map(src -> src.getEsReserva() != null ? src.getEsReserva() : false,
                    TicketEntradaDto::setEsReserva);
        });

        // === AbonoMensual → AbonoMensualDTO ===
        mapper.typeMap(AbonoMensual.class, AbonoMensualDTO.class).addMappings(m -> {
            m.map(AbonoMensual::getId, AbonoMensualDTO::setId);
            m.map(AbonoMensual::getUsuarioId, AbonoMensualDTO::setUsuarioId);

            m.map(src -> src.getEspacio() != null ? src.getEspacio().getId() : null,
                    AbonoMensualDTO::setEspacioId);

            m.map(src -> src.getTipoVehiculo() != null ? src.getTipoVehiculo().getId() : null,
                    AbonoMensualDTO::setTipoVehiculoId);

            m.map(src -> src.getTarifa() != null ? src.getTarifa().getId() : null,
                    AbonoMensualDTO::setTarifaId);

            m.map(AbonoMensual::getFechaInicio, AbonoMensualDTO::setFechaInicio);
            m.map(AbonoMensual::getFechaFin, AbonoMensualDTO::setFechaFin);

            m.map(src -> src.getEstado() != null ? src.getEstado().name() : null,
                    AbonoMensualDTO::setEstado);
        });

        // === Reserva → ReservaDTO ===
        mapper.typeMap(Reserva.class, ReservaDTO.class).addMappings(m -> {
            m.map(src -> src.getEspacio() != null ? src.getEspacio().getId() : null,
                    ReservaDTO::setEspacioId);

            m.map(src -> src.getTipoVehiculo() != null ? src.getTipoVehiculo().getId() : null,
                    ReservaDTO::setTipoVehiculoId);

            m.map(src -> src.getEstado() != null ? src.getEstado().name() : null,
                    ReservaDTO::setEstado);
        });

        return mapper;
    }
}
