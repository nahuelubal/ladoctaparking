// src/app/core/models/reserva.model.ts
export type EstadoReserva = 'ACTIVA' | 'CANCELADA' | 'FINALIZADA';

export interface ReservaDTO {
  id: number;
  usuarioId: number;
  espacioId: number;
  tipoVehiculoId: number;
  estado: EstadoReserva;
  fechaInicio: string; // 'yyyy-MM-dd HH:mm'
  fechaFin: string;    // idem
}

export interface CrearReservaRequest {
  usuarioId: number;
  espacioId: number;
  tipoVehiculoId: number;
  fechaInicio: string; // ISO local (con minutos)
  fechaFin: string;
}
