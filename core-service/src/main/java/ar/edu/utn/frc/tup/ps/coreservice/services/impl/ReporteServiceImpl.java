package ar.edu.utn.frc.tup.ps.coreservice.services.impl;

import ar.edu.utn.frc.tup.ps.coreservice.dto.reportes.*;
import ar.edu.utn.frc.tup.ps.coreservice.entities.AbonoMensual;
import ar.edu.utn.frc.tup.ps.coreservice.entities.EstadoTicket;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Ticket;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.AbonoMensualRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.EspacioRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.PagoRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.TicketRepository;
import ar.edu.utn.frc.tup.ps.coreservice.services.ReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReporteServiceImpl implements ReporteService {

    private final TicketRepository ticketRepository;
    private final PagoRepository pagoRepository;
    private final AbonoMensualRepository abonoMensualRepository;
    private final EspacioRepository espacioRepository;

    // ======================= OCUPACIÓN ===========================
    @Override
    public OcupacionDTO getOcupacionActualYDiaria(LocalDate from, LocalDate to) {
        if (from == null) from = LocalDate.now().minusDays(6);
        if (to == null) to = LocalDate.now();

        int capacidad = (int) espacioRepository.count();
        LocalDateTime now = LocalDateTime.now();
        int ocupadosAhora = (int) ticketRepository.countActivosEn(now);
        int libres = Math.max(0, capacidad - ocupadosAhora);
        double porc = capacidad == 0 ? 0d : (ocupadosAhora * 100.0 / capacidad);

        List<OcupacionDiariaDTO> diarios = new ArrayList<>();
        LocalDate cursor = from;
        while (!cursor.isAfter(to)) {
            LocalDateTime ref = cursor.atTime(12, 0);
            int ocupados = (int) ticketRepository.countActivosEn(ref);
            double p = capacidad == 0 ? 0d : (ocupados * 100.0 / capacidad);
            diarios.add(new OcupacionDiariaDTO(cursor, ocupados, round1(p)));
            cursor = cursor.plusDays(1);
        }

        return new OcupacionDTO(capacidad, ocupadosAhora, libres, round1(porc), diarios);
    }

    // ======================= INGRESOS ===========================
    @Override
    public IngresosResumenDTO getIngresos(LocalDateTime from, LocalDateTime to) {
        if (from == null) from = LocalDate.now().minusDays(30).atStartOfDay();
        if (to == null) to = LocalDate.now().atTime(23, 59, 59);

        List<Object[]> result = pagoRepository.findIngresosAgrupadosPorDia(from, to);
        List<IngresoItemDTO> items = result.stream()
                .map(r -> new IngresoItemDTO(
                        r[0].toString(),
                        (BigDecimal) r[1],
                        ((Long) r[2])
                ))
                .collect(Collectors.toList());

        BigDecimal total = items.stream()
                .map(IngresoItemDTO::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new IngresosResumenDTO(items, total);
    }

    // ======================= ABONOS ===========================
    @Override
    public AbonoEstadoDTO getAbonosPorEstado(String estado, LocalDate from, LocalDate to) {
        AbonoMensual.EstadoAbono est;
        try {
            est = AbonoMensual.EstadoAbono.valueOf(estado.toUpperCase());
        } catch (Exception e) {
            est = AbonoMensual.EstadoAbono.VENCIDO;
        }

        List<AbonoMensual> abonos;
        if (from != null && to != null) {
            abonos = abonoMensualRepository.findByEstadoAndFechaFinBetween(est, from, to);
        } else {
            abonos = abonoMensualRepository.findByEstado(est, org.springframework.data.domain.Pageable.unpaged()).getContent();
        }

        List<AbonoItemDTO> items = abonos.stream()
                .map(a -> new AbonoItemDTO(
                        a.getId(),
                        (a.getUsuarioId() != null ? "Usuario " + a.getUsuarioId() : "Sin usuario"),
                        a.getFechaFin(),
                        a.getEstado().name()
                ))
                .collect(Collectors.toList());

        return new AbonoEstadoDTO((long) items.size(), items);
    }

    // ======================= OCUPACIÓN POR FRANJA ===========================
    @Override
    public List<FranjaHorariaDTO> getOcupacionPorFranja(LocalDateTime from, LocalDateTime to, String bucket) {
        if (from == null) from = LocalDate.now().minusDays(7).atStartOfDay();
        if (to == null) to = LocalDate.now().atTime(23, 59, 59);
        int horas = switch (bucket == null ? "HOUR" : bucket.toUpperCase()) {
            case "2H" -> 2;
            case "3H" -> 3;
            default -> 1;
        };

        int capacidad = (int) espacioRepository.count();
        List<Ticket> tickets = ticketRepository.findBetweenDates(from, to);

        List<FranjaHorariaDTO> out = new ArrayList<>();
        LocalDateTime cursor = from;

        while (!cursor.isAfter(to)) {
            LocalDateTime fin = cursor.plusHours(horas);
            int max = 0;
            List<Integer> muestras = new ArrayList<>();
            LocalDateTime t = cursor;
            while (!t.isAfter(fin)) {
                final LocalDateTime ref = t;
                int activos = (int) tickets.stream()
                        .filter(x -> x.getHoraEntrada().isBefore(ref) &&
                                (x.getHoraSalida() == null || x.getHoraSalida().isAfter(ref)) &&
                                x.getEstado() != EstadoTicket.CANCELADO)
                        .count();
                max = Math.max(max, activos);
                muestras.add(activos);
                t = t.plusMinutes(15);
            }
            double promedio = muestras.isEmpty() ? 0d :
                    muestras.stream().mapToInt(Integer::intValue).average().orElse(0d);
            out.add(new FranjaHorariaDTO(cursor, fin, max, round1(promedio * 100.0 / capacidad)));
            cursor = fin;
        }
        return out;
    }

    // ======================= HELPERS ===========================
    private static Double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}
