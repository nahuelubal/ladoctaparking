package ar.edu.utn.frc.tup.ps.coreservice.repositories;

import ar.edu.utn.frc.tup.ps.coreservice.entities.EstadoPago;
import ar.edu.utn.frc.tup.ps.coreservice.entities.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Long> {
    List<Pago> findByTicketId(Long ticketId);
    List<Pago> findByTicketIdAndEstado(Long ticketId, EstadoPago estadoPago);
    Pago getByAbono_Id(Long abonoId);
    Pago findTopByAbono_IdOrderByFechaPagoDesc(Long abonoId);
    Pago findTopByAbono_IdAndEstadoOrderByFechaPagoDesc(Long abonoId, EstadoPago estadoPago);
    @Query("""
    SELECT DATE(p.fechaPago) as fecha, SUM(p.monto) as total, COUNT(p.id) as cantidad
    FROM Pago p
    WHERE p.estado = 'COMPLETADO'
      AND p.fechaPago BETWEEN :from AND :to
    GROUP BY DATE(p.fechaPago)
    ORDER BY DATE(p.fechaPago)
""")
    List<Object[]> findIngresosAgrupadosPorDia(@Param("from") LocalDateTime from,
                                               @Param("to") LocalDateTime to);
    @Query("""
       SELECT YEAR(p.fechaPago),
              MONTH(p.fechaPago),
              SUM(p.monto)
       FROM Pago p
       WHERE p.fechaPago BETWEEN :from AND :to
       GROUP BY YEAR(p.fechaPago), MONTH(p.fechaPago)
       ORDER BY 1, 2
       """)
    List<Object[]> findIngresosAgrupadosPorMes(LocalDateTime from, LocalDateTime to);

    @Query("""
       SELECT YEAR(p.fechaPago) AS anio,
              SUM(p.monto) AS total
       FROM Pago p
       WHERE p.fechaPago BETWEEN :from AND :to
       GROUP BY YEAR(p.fechaPago)
       ORDER BY 1
       """)
    List<Object[]> findIngresosAgrupadosPorAnio(LocalDateTime from, LocalDateTime to);

    List<Pago> findByTicket_UsuarioIdOrderByFechaPagoDesc(Long usuarioId);

    List<Pago> findByAbono_UsuarioIdOrderByFechaPagoDesc(Long usuarioId);

    List<Pago> findByTicket_UsuarioIdOrAbono_UsuarioIdOrderByFechaPagoDesc(Long id1, Long id2);
    boolean existsByAbono_IdAndEstado(Long abonoId,EstadoPago estadoPago);
}

