package ar.edu.utn.frc.tup.ps.coreservice.config;
import ar.edu.utn.frc.tup.ps.coreservice.dto.TicketEntradaDto;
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

        mapper.typeMap(Ticket.class, TicketEntradaDto.class).addMappings(m -> {
            m.map(src -> src.getTipoVehiculo() != null ? src.getTipoVehiculo().getNombre() : null,
                    TicketEntradaDto::setTipoVehiculo);
            m.map(src -> src.getEspacio() != null ? src.getEspacio().getCodigo() : null,
                    TicketEntradaDto::setEspacioCodigo);
            m.map(src -> src.getTarifaUsada() != null ? src.getTarifaUsada().getMontoPorHora() : null,
                    TicketEntradaDto::setMontoPorHora);
        });

        return mapper;
    }
}
