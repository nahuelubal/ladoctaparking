package ar.edu.utn.frc.tup.ps.user_service.service;

import ar.edu.utn.frc.tup.ps.user_service.dto.NotificacionCreateDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.client.RestTemplate;


@Service
@RequiredArgsConstructor
public class NotificacionClient {

    private final RestTemplate restTemplate;

    public void crear(NotificacionCreateDTO dto) {
        String url = "http://core-service:8082/api/notificaciones";
        restTemplate.postForEntity(url, dto, Void.class);
    }
}

