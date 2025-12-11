package ar.edu.utn.frc.tup.ps.coreservice.services;

import ar.edu.utn.frc.tup.ps.coreservice.entities.Reserva;

public interface ReservaNotificationService {
    void sendConfirmacion(Reserva r);
    void sendCancelacion(Reserva r);
    void sendRecordatorioDiaAnterior(Reserva r);
    void sendRecordatorioProximo(Reserva r);
}
