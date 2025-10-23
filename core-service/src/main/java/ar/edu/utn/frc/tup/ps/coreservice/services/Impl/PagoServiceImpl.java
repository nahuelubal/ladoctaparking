package ar.edu.utn.frc.tup.ps.coreservice.services.Impl;

import ar.edu.utn.frc.tup.ps.coreservice.Dtos.PagoCreacionDTO;
import ar.edu.utn.frc.tup.ps.coreservice.Dtos.PagoDTO;
import ar.edu.utn.frc.tup.ps.coreservice.entities.*;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.MetodoPagoRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.PagoRepository;
import ar.edu.utn.frc.tup.ps.coreservice.repositories.TicketRepository;
import ar.edu.utn.frc.tup.ps.coreservice.services.PagoService;
import com.mercadopago.client.preference.PreferenceClient;
import com.mercadopago.client.preference.PreferenceItemRequest;
import com.mercadopago.client.preference.PreferenceBackUrlsRequest;
import com.mercadopago.client.preference.PreferenceRequest;


import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PagoServiceImpl implements PagoService {

    private final PagoRepository pagoRepository;
    private final MetodoPagoRepository metodoPagoRepository;
    private final TicketRepository ticketRepository;
    private final ModelMapper modelMapper;

    @Value("${mercadopago.access-token}")
    private String mpAccessToken;

    @Override
    public PagoDTO crearPago(PagoCreacionDTO dto) {
        Ticket ticket = ticketRepository.findById(dto.getTicketId())
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));

        MetodoPago metodoPago = metodoPagoRepository.findById(dto.getMetodoPagoId())
                .orElseThrow(() -> new RuntimeException("Método de pago no encontrado"));

        Pago pago = new Pago();
        pago.setTicket(ticket);
        pago.setMetodoPago(metodoPago);
        pago.setMonto(dto.getMonto() != null ? dto.getMonto() : ticket.getMontoTotal());
        pago.setFechaPago(LocalDateTime.now());
        pago.setEstado(EstadoPago.PENDIENTE);

        pago = pagoRepository.save(pago);

        String qrUrl = null;

        if ("Mercado Pago".equalsIgnoreCase(metodoPago.getNombre())) {
            qrUrl = generarLinkMercadoPago(pago);
        }

        PagoDTO dtoResponse = modelMapper.map(pago, PagoDTO.class);
        dtoResponse.setMetodoPagoNombre(metodoPago.getNombre());
        dtoResponse.setQrUrl(qrUrl);

        return dtoResponse;
    }

    @Override
    public PagoDTO completarPago(Long pagoId) {
        Pago pago = pagoRepository.findById(pagoId)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado"));

        pago.setEstado(EstadoPago.COMPLETADO);
        pago.setFechaPago(LocalDateTime.now());

        pagoRepository.save(pago);
        return modelMapper.map(pago, PagoDTO.class);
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

    private String generarLinkMercadoPago(Pago pago) {
        try {
            PreferenceClient client = new PreferenceClient();

            PreferenceItemRequest item = PreferenceItemRequest.builder()
                    .title("Pago Ticket #" + pago.getTicket().getCodigoUnico())
                    .quantity(1)
                    .unitPrice(pago.getMonto())
                    .currencyId("ARS")
                    .build();

            PreferenceBackUrlsRequest backUrls = PreferenceBackUrlsRequest.builder()
                    .success("http://localhost:4200/pago-exitoso")
                    .failure("http://localhost:4200/pago-fallido")
                    .pending("http://localhost:4200/pago-pendiente")
                    .build();

            PreferenceRequest request = PreferenceRequest.builder()
                    .items(List.of(item))
                    .backUrls(backUrls)
                    .autoReturn("approved")
                    .build();

            // 👇 El método devuelve un Preference, no PreferenceResponse
            com.mercadopago.resources.preference.Preference preference = client.create(request);

            return preference.getInitPoint(); // URL del Checkout Pro

        } catch (MPException | MPApiException e) {
            throw new RuntimeException("Error generando link de Mercado Pago", e);
        }
    }


}

