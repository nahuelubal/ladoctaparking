// src/app/core/models/reserva.model.ts

export type EstadoReserva = 'ACTIVA' | 'CANCELADA' | 'FINALIZADA';

export interface ReservaDTO {
  id: number;
  usuarioId: number;
  espacioId: number;
  tipoVehiculoId: number;

  patente: string;   // <-- NUEVO: viene del backend

  estado: EstadoReserva;
  fechaInicio: string;
  fechaFin: string;
}

export interface CrearReservaRequest {
  usuarioId: number;
  espacioId: number;
  tipoVehiculoId: number;

  patente: string;  // <-- NUEVO: requerido por tu backend

  fechaInicio: string; // 'yyyy-MM-ddTHH:mm'
  fechaFin: string;
}
