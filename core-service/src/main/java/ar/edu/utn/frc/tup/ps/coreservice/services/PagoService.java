package ar.edu.utn.frc.tup.ps.coreservice.services;

import ar.edu.utn.frc.tup.ps.coreservice.dto.PagoCreacionDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.PagoDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.PagoHistorialDto;
import ar.edu.utn.frc.tup.ps.coreservice.entities.MetodoPago;
import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface PagoService {

    /**
     * Crear un pago en el sistema y generar URL/QR de Mercado Pago si aplica
     */
    PagoDTO crearPago(PagoCreacionDTO dto);
    /**
     * Crear un pago asociado a un abono mensual
     */
    PagoDTO crearPagoAbono(Long abonoId, Long metodoPagoId);

    /**
     * Marcar un pago como completado (usualmente después de confirmación de Mercado Pago)
     */
    PagoDTO completarPago(Long pagoId);

    /**
     * Obtener todos los pagos de un ticket
     */
    List<PagoDTO> obtenerPagosPorTicket(Long ticketId);

    /**
     * Obtener todos los pagos (historial)
     */
    List<PagoDTO> obtenerTodosLosPagos();

    /**
     * Obtener un pago por ID
     */
    Optional<PagoDTO> obtenerPagoPorId(Long id);
    /**
     * Obtener todos los metodos de pagos
     */
    List<MetodoPago>obtenerMetodosPago();
    /**
     * Confirmar el pago de abono
     */
    public void confirmarPagoAbono(Long abonoId);
    void procesarWebhook(Map<String, Object> body, String type, String idTopic) throws MPException, MPApiException;
    List<PagoHistorialDto> getPagosByUsuario(Long usuarioId);
}

