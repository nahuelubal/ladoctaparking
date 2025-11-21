package ar.edu.utn.frc.tup.ps.coreservice.services.impl;

import ar.edu.utn.frc.tup.ps.coreservice.config.QrGenerator;
import ar.edu.utn.frc.tup.ps.coreservice.dto.PagoCreacionDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.PagoDTO;
import ar.edu.utn.frc.tup.ps.coreservice.dto.PagoHistorialDto;
import ar.edu.utn.frc.tup.ps.coreservice.entities.*;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.AbonoMensualRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.MetodoPagoRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.PagoRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.TicketRepository;
import ar.edu.utn.frc.tup.ps.coreservice.services.PagoService;
import com.mercadopago.client.payment.PaymentClient;
import com.mercadopago.client.preference.PreferenceClient;
import com.mercadopago.client.preference.PreferenceItemRequest;
import com.mercadopago.client.preference.PreferenceBackUrlsRequest;
import com.mercadopago.client.preference.PreferenceRequest;


import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;
import com.mercadopago.resources.payment.Payment;
import com.mercadopago.resources.preference.Preference;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PagoServiceImpl implements PagoService {

    private final PagoRepository pagoRepository;
    private final MetodoPagoRepository metodoPagoRepository;
    private final TicketRepository ticketRepository;
    private final AbonoMensualRepository abonoRepository;
    private final ModelMapper modelMapper;
    private final QrGenerator qrGenerator;

    @Value("${mercadopago.access-token}")
    private String mpAccessToken;

    @Override
    @Transactional
    public PagoDTO crearPago(PagoCreacionDTO dto) {
        Ticket ticket = ticketRepository.findById(dto.getTicketId())
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));

        MetodoPago metodoPago = metodoPagoRepository.findById(dto.getMetodoPagoId())
                .orElseThrow(() -> new RuntimeException("Método de pago no encontrado"));
        if (ticket.getMontoTotal() == null) {
            throw new RuntimeException("No se puede crear el pago sin monto.");
        }
        String qrUrl = null;
        String qrBase64 = null;
        String alias = "ladoctaparking.mp";
        Pago pago = new Pago();
        pago.setTicket(ticket);
        pago.setMetodoPago(metodoPago);
        pago.setMonto(ticket.getMontoTotal());
        pago.setFechaPago(LocalDateTime.now());
        if ("Efectivo".equalsIgnoreCase(metodoPago.getNombre())) {
            pago.setEstado(EstadoPago.COMPLETADO);
            pago = pagoRepository.save(pago);

            ticket.setEstado(EstadoTicket.PAGADO);
            ticketRepository.save(ticket);
        } else if ("Mercado Pago".equalsIgnoreCase(metodoPago.getNombre())) {
            pago.setEstado(EstadoPago.PENDIENTE);
            pago = pagoRepository.save(pago);
            try {
                qrUrl = generarLinkMercadoPago(pago);
                qrBase64 = qrGenerator.generateBase64(qrUrl);
            } catch (Exception e) {
                throw new RuntimeException("Error generando link de Mercado Pago: " + e.getMessage(), e);
            }
        }
        PagoDTO pagoDTOResponse = mapToDto(pago);
        pagoDTOResponse.setQrUrl(qrUrl);
        pagoDTOResponse.setQrBase64(qrBase64);
        pagoDTOResponse.setAlias(alias);
        log.info("🔗 Link generado: " + qrUrl);
        return pagoDTOResponse;
    }

    @Override
    public PagoDTO crearPagoAbono(Long abonoId, Long metodoPagoId) {
        AbonoMensual abono = abonoRepository.findById(abonoId)
                .orElseThrow(() -> new RuntimeException("Abono no encontrado"));

        MetodoPago metodoPago = metodoPagoRepository.findById(metodoPagoId)
                .orElseThrow(() -> new RuntimeException("Método de pago no encontrado"));

        Pago pagoPendiente = pagoRepository
                .findTopByAbono_IdAndEstadoOrderByFechaPagoDesc(abonoId, EstadoPago.PENDIENTE);

        if (pagoPendiente != null) {
            log.info("🔄 Reutilizando pago pendiente existente #" + pagoPendiente.getId());
            String link = generarLinkMercadoPagoAbono(pagoPendiente);

            PagoDTO dto = mapToDto(pagoPendiente);
            dto.setQrUrl(link);
            return dto;
        }


        Pago nuevo = new Pago();
        nuevo.setAbono(abono);
        nuevo.setMetodoPago(metodoPago);
        nuevo.setMonto(abono.getTarifa().getMontoMensual());
        nuevo.setFechaPago(LocalDateTime.now());
        nuevo.setEstado(EstadoPago.PENDIENTE);
        nuevo = pagoRepository.save(nuevo);

        String link = generarLinkMercadoPagoAbono(nuevo);

        PagoDTO dto = mapToDto(nuevo);
        dto.setQrUrl(link);
        return dto;
    }

    @Override
    @Transactional
    public PagoDTO completarPago(Long pagoId) {
        Pago pago = pagoRepository.findById(pagoId)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado"));

        pago.setEstado(EstadoPago.COMPLETADO);
        Pago saved = pagoRepository.save(pago);

        Ticket ticket = pago.getTicket();
        ticket.setEstado(EstadoTicket.PAGADO);
        ticketRepository.save(ticket);

        return mapToDto(saved);
    }

    @Override
    public List<PagoDTO> obtenerPagosPorTicket(Long ticketId) {
        return pagoRepository.findByTicketId(ticketId)
                .stream()
                .map(p -> {
                    PagoDTO dto = modelMapper.map(p, PagoDTO.class);
                    dto.setMetodoPagoNombre(p.getMetodoPago().getNombre());
                    return dto;
                }).toList();
    }

    @Override
    public List<PagoDTO> obtenerTodosLosPagos() {
        return pagoRepository.findAll()
                .stream()
                .map(p -> {
                    PagoDTO dto = modelMapper.map(p, PagoDTO.class);
                    dto.setMetodoPagoNombre(p.getMetodoPago().getNombre());
                    return dto;
                }).toList();
    }

    @Override
    public Optional<PagoDTO> obtenerPagoPorId(Long id) {
        return pagoRepository.findById(id)
                .map(p -> {
                    PagoDTO dto = modelMapper.map(p, PagoDTO.class);
                    dto.setMetodoPagoNombre(p.getMetodoPago().getNombre());
                    return dto;
                });
    }

    @Override
    public List<MetodoPago> obtenerMetodosPago() {
        return metodoPagoRepository.findAll()
                .stream().toList();
    }

    private String generarLinkMercadoPago(Pago pago) {
        try {
            log.info("🟢 Generando preferencia de Mercado Pago para Ticket #" + pago.getTicket().getCodigoUnico());
            log.info("💰 Monto: " + pago.getMonto());

            com.mercadopago.MercadoPagoConfig.setAccessToken(mpAccessToken);

            PreferenceClient client = new PreferenceClient();

            BigDecimal unitPrice = pago.getMonto().setScale(2, RoundingMode.HALF_UP);

            PreferenceItemRequest item = PreferenceItemRequest.builder()
                    .title("Pago Ticket #" + pago.getTicket().getCodigoUnico())
                    .quantity(1)
                    .unitPrice(unitPrice)
                    .currencyId("ARS")
                    .build();

            PreferenceBackUrlsRequest backUrls = PreferenceBackUrlsRequest.builder()
                    .success("https://webhook.site/928ec0ef-1489-4e9f-a601-4ce5bbe70e48")
                    .failure("https://webhook.site/928ec0ef-1489-4e9f-a601-4ce5bbe70e48")
                    .pending("https://webhook.site/928ec0ef-1489-4e9f-a601-4ce5bbe70e48")
                    .build();

            PreferenceRequest request = PreferenceRequest.builder()
                    .items(List.of(item))
                    .backUrls(backUrls)
                    .autoReturn("approved")
                    .externalReference(String.valueOf(pago.getId()))
                    .build();

            Preference preference = client.create(request);

            String initPoint = preference.getInitPoint();
            log.info("✅ Link de pago generado: " + initPoint);

            // 🔹 Genera QR base64 escaneable
            String qrBase64 = qrGenerator.generateBase64(initPoint);


            // 🔹 Retorna el link (por si querés abrirlo) y loguea QR
            log.info("🖼️ QR generado en base64: OK (" + qrBase64.length() + " bytes)");
            return initPoint;

        } catch (MPApiException e) {
            int status = e.getApiResponse() != null ? e.getApiResponse().getStatusCode() : -1;
            String body = e.getApiResponse() != null ? e.getApiResponse().getContent() : "<sin cuerpo>";

            log.info("❌ MercadoPago API Error ------------------------------");
            log.info("HTTP Status: " + status);
            log.info("Respuesta completa:");
            log.info(body);
            log.info("------------------------------------------------------");

            throw new RuntimeException("Error generando link de Mercado Pago: " + body, e);
        } catch (MPException e) {
            e.printStackTrace();
            throw new RuntimeException("Error generando link de Mercado Pago (MPException)", e);
        }
    }
    private String generarLinkMercadoPagoAbono(Pago pago) {
        try {
            log.info("🟢 Generando preferencia de Mercado Pago para Abono #" + pago.getAbono().getId());
            log.info("💰 Monto: " + pago.getMonto());

            com.mercadopago.MercadoPagoConfig.setAccessToken(mpAccessToken);
            PreferenceClient client = new PreferenceClient();

            PreferenceBackUrlsRequest backUrls = PreferenceBackUrlsRequest.builder()
                    .success("http://localhost:4200/pago-exitoso")
                    .failure("http://localhost:4200/pago-fallido")
                    .pending("http://localhost:4200/pago-pendiente")
                    .build();

            PreferenceItemRequest item = PreferenceItemRequest.builder()
                    .title("Renovación Abono #" + pago.getAbono().getId())
                    .quantity(1)
                    .unitPrice(pago.getMonto().setScale(2, RoundingMode.HALF_UP))
                    .currencyId("ARS")
                    .build();

            String urlWebhook = "https://unlaureled-lyndon-pseudolegal.ngrok-free.dev/api/pagos/webhook";

            PreferenceRequest request = PreferenceRequest.builder()
                    .backUrls(backUrls)
                    .notificationUrl(urlWebhook)
                    .externalReference(pago.getId().toString())
                    .items(List.of(item))
                    .build();

            Preference preference = client.create(request);

            String initPoint = preference.getInitPoint();
            log.info("✅ Link de pago generado: " + initPoint);

            return initPoint;

        } catch (MPApiException e) {
            log.error("❌ Error generando link de Mercado Pago. Status: " + e.getStatusCode());
            log.error("❌ Response: " + e.getApiResponse().getContent());
            throw new RuntimeException("Error generando link de Mercado Pago: " + e.getApiResponse().getContent(), e);

        } catch (MPException e) {
            log.error("❌ Error SDK Mercado Pago", e);
            throw new RuntimeException("Error SDK Mercado Pago", e);
        }
    }
    @Transactional
    public void confirmarPagoAbono(Long abonoId) {
        AbonoMensual abono = abonoRepository.findById(abonoId)
                .orElseThrow(() -> new EntityNotFoundException("Abono no encontrado"));

        abono.setEstado(AbonoMensual.EstadoAbono.ACTIVO);
        abonoRepository.save(abono);
        Pago pago = pagoRepository.getByAbono_Id(abonoId);
        pago.setEstado(EstadoPago.COMPLETADO);
        pagoRepository.save(pago);
        log.info("✅ Abono #" + abonoId + " confirmado y marcado como pagado.");
    }

    public void procesarWebhook(Map<String, Object> body, String type, String idTopic) throws MPException, MPApiException {
        if ("payment".equals(type)) {
            String paymentId = body.get("data") != null ? ((Map<String, Object>) body.get("data")).get("id").toString() : idTopic;

            PaymentClient client = new PaymentClient();
            Payment payment = client.get(Long.valueOf(paymentId));

            if ("approved".equalsIgnoreCase(payment.getStatus())) {

                Long pagoId = Long.valueOf(payment.getExternalReference());
                Pago pago = pagoRepository.findById(pagoId)
                        .orElseThrow(() -> new RuntimeException("Pago no encontrado"));

                pago.setEstado(EstadoPago.COMPLETADO);
                pagoRepository.save(pago);

                log.info("💲 Pago #" + pagoId + " confirmado AUTOMÁTICAMENTE por webhook.");
            }
        }
    }

    @Override
    public List<PagoHistorialDto> getPagosByUsuario(Long usuarioId) {
        var pagos = pagoRepository.findByTicket_UsuarioIdOrAbono_UsuarioIdOrderByFechaPagoDesc(
                usuarioId, usuarioId
        );

        return pagos.stream()
                .map(this::toHistorialDTO)
                .toList();
    }


    private PagoDTO mapToDto(Pago pago) {
        PagoDTO dto = new PagoDTO();
        dto.setId(pago.getId());
        dto.setTicketId(pago.getTicket() != null ? pago.getTicket().getId() : null);
        dto.setMetodoPagoNombre(pago.getMetodoPago() != null ? pago.getMetodoPago().getNombre() : null);
        dto.setMonto(pago.getMonto());
        dto.setFechaPago(pago.getFechaPago());
        dto.setEstado(pago.getEstado() != null ? pago.getEstado().name() : null);
        return dto;
    }
    private PagoHistorialDto toHistorialDTO(Pago pago) {

        PagoHistorialDto dto = new PagoHistorialDto();
        dto.setId(pago.getId());
        dto.setFechaPago(pago.getFechaPago());
        dto.setMonto(pago.getMonto());
        dto.setEstado(pago.getEstado().name());
        dto.setMetodoPago(pago.getMetodoPago().getNombre());


        if (pago.getTicket() != null) {
            dto.setTicketId(pago.getTicket().getId());
            dto.setTicketCodigo(pago.getTicket().getCodigoUnico());
            dto.setPatente(pago.getTicket().getPatente());
        }


        if (pago.getAbono() != null) {
            dto.setAbonoId(pago.getAbono().getId());

            var inicio = pago.getAbono().getFechaInicio();
            String mes = inicio.getMonth().getDisplayName(TextStyle.FULL, new Locale("es"));
            dto.setAbonoMes(mes.substring(0, 1).toUpperCase() + mes.substring(1) + " " + inicio.getYear());
            dto.setPatente(pago.getAbono().getPatente());
        }

        return dto;
    }
}

