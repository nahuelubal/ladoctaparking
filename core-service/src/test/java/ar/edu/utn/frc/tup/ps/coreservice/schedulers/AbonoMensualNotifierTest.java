package ar.edu.utn.frc.tup.ps.coreservice.schedulers;
import ar.edu.utn.frc.tup.ps.coreservice.dto.UserInfoDTO;
import ar.edu.utn.frc.tup.ps.coreservice.entities.AbonoMensual;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.AbonoMensualRepository;
import ar.edu.utn.frc.tup.ps.coreservice.services.EmailService;
import ar.edu.utn.frc.tup.ps.coreservice.services.impl.UserServiceClient;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
import java.util.List;

import static ar.edu.utn.frc.tup.ps.coreservice.entities.AbonoMensual.EstadoAbono.ACTIVO;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AbonoMensualNotifierTest {

    @Test
    void enviaAvisos_sieteDias_y_unDia() {
        AbonoMensualRepository repo = mock(AbonoMensualRepository.class);
        UserServiceClient userClient = mock(UserServiceClient.class);
        EmailService email = mock(EmailService.class);

        AbonoMensualNotifier notifier = new AbonoMensualNotifier(repo, userClient, email);

        // Abono que vence en 7 días
        AbonoMensual a7 = new AbonoMensual();
        a7.setUsuarioId(1L); a7.setEstado(ACTIVO); a7.setFechaFin(LocalDate.now().plusDays(7));
        // Abono que vence en 1 día
        AbonoMensual a1 = new AbonoMensual();
        a1.setUsuarioId(2L); a1.setEstado(ACTIVO); a1.setFechaFin(LocalDate.now().plusDays(1));

        when(repo.findByEstadoAndFechaFin(eq(ACTIVO), eq(LocalDate.now().plusDays(7))))
                .thenReturn(List.of(a7));
        when(repo.findByEstadoAndFechaFin(eq(ACTIVO), eq(LocalDate.now().plusDays(1))))
                .thenReturn(List.of(a1));

        UserInfoDTO u1 = new UserInfoDTO(); u1.setNombre("Sofi"); u1.setEmail("sofi@test.com");
        UserInfoDTO u2 = new UserInfoDTO(); u2.setNombre("Ceci"); u2.setEmail("ceci@test.com");

        when(userClient.obtenerUsuarioPorId(1L)).thenReturn(u1);
        when(userClient.obtenerUsuarioPorId(2L)).thenReturn(u2);

        // Ejecutamos métodos privados vía API pública del componente
        notifier.avisoSieteDias();
        notifier.avisoUnDia();

        verify(email, times(2)).sendEmail(anyString(), anyString(), anyString());
        ArgumentCaptor<String> subj = ArgumentCaptor.forClass(String.class);
        verify(email, times(2)).sendEmail(anyString(), subj.capture(), anyString());

        // chequeo subjects razonables
        boolean contieneSiete = subj.getAllValues().stream().anyMatch(s -> s.contains("7"));
        boolean contieneManiana = subj.getAllValues().stream().anyMatch(s -> s.toLowerCase().contains("mañana") || s.toLowerCase().contains("manana"));
        assert(contieneSiete && contieneManiana);
    }
}
