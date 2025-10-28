import { Component, Inject, OnInit } from '@angular/core';
import { DatePipe } from '@angular/common';
import { MAT_DIALOG_DATA, MatDialogRef, MatDialogActions, MatDialogContent } from '@angular/material/dialog';
import { MatIcon } from "@angular/material/icon";
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { PagoService } from '../../../core/services/pago.service';
import { TicketService } from '../../../core/services/ticket.service';
import { TarifaService } from '../../../core/services/tarifa.service';

@Component({
  selector: 'app-procesar-salida-dialog',
  templateUrl: './salida-dialog.html',
  styleUrls: ['./salida-dialog.css'],
  imports: [MatDialogActions, MatDialogContent, DatePipe, MatIcon, MatProgressSpinnerModule]
})
export class SalidaDialog implements OnInit {

  metodoPago: string = 'efectivo';
  qrUrl: string | null = null;
  cargandoQR = false;
  pagoId: number | null = null;

  tarifas: any[] = [];
  tarifaActual: any;
  horaSalidaPreview: Date = new Date();
  metodos: any[] = [];

  constructor(
    public dialogRef: MatDialogRef<SalidaDialog>,
    @Inject(MAT_DIALOG_DATA) public data: any,
    private pagoService: PagoService,
    private ticketService: TicketService,
    private tarifaService: TarifaService
  ) {}

  ngOnInit(): void {
    // Obtener tarifas
    this.tarifaService.getTarifas().subscribe(t => {
      this.tarifas = t;

      const tipo =
        typeof this.data.tipoVehiculo === 'string'
          ? this.data.tipoVehiculo.toLowerCase()
          : this.data.tipoVehiculo?.nombre?.toLowerCase() ?? '';

      this.tarifaActual = this.tarifas.find(
        (x) => x.tipoVehiculo?.nombre?.toLowerCase() === tipo
      );

      if (this.tarifaActual) {
        this.data.montoTotal = this.calcularMonto(this.data);
      }
    });

    // Obtener métodos de pago
    this.pagoService.getMetodos().subscribe(m => {
      this.metodos = m;
    });
  }

  // ==========================
  // UTILIDADES
  // ==========================

  private normalizar(nombre: string): string {
    return nombre.toLowerCase().replace(/\s+/g, '');
  }

  /** Cambiar método de pago */
  cambiarMetodo(nombre: string): void {
    this.metodoPago = this.normalizar(nombre);
    this.qrUrl = null;
    this.pagoId = null;
  }

  /** Calcula monto total dinámico */
  calcularMonto(ticket: any): number {
    if (!ticket || !ticket.horaEntrada || !this.tarifaActual) return 0;

    const entrada = new Date(ticket.horaEntrada);
    const salida = new Date(this.data.horaSalida || this.horaSalidaPreview);
    const diffHoras = Math.max(
      1,
      Math.ceil((salida.getTime() - entrada.getTime()) / (1000 * 60 * 60))
    );
    return diffHoras * this.tarifaActual.montoPorHora;
  }

  /** Calcula duración visual */
  calcularDuracion(entrada: string, salida: Date): string {
    const start = new Date(entrada);
    const end = salida;
    const horas = Math.ceil((end.getTime() - start.getTime()) / (1000 * 60 * 60));
    return `${horas}h`;
  }

  cancelar(): void {
    this.dialogRef.close({ confirmado: false });
  }

  // ==========================
  // FLUJO DE PAGOS
  // ==========================

  /** 1️⃣ Generar enlace de pago con MP */
  private generarLinkMercadoPago(): void {
    this.cargandoQR = true;

    this.ticketService.registrarSalida(this.data.id).subscribe({
      next: (ticketActualizado) => {
        this.data = ticketActualizado;

        const metodo = this.metodos.find(m => this.normalizar(m.nombre) === 'mercadopago');
        if (!metodo) {
          console.error('Método Mercado Pago no configurado en la BD.');
          this.cargandoQR = false;
          return;
        }

        const body = {
          ticketId: ticketActualizado.id,
          metodoPagoId: metodo.id
        };

        this.pagoService.crearPago(body).subscribe({
          next: (pago) => {
            this.pagoId = pago.id;
            this.qrUrl = pago.qrUrl;
            this.cargandoQR = false;

            if (this.qrUrl) {
              window.open(this.qrUrl, '_blank');
            }
          },
          error: (err) => {
            console.error('❌ Error al crear pago Mercado Pago:', err);
            this.cargandoQR = false;
          }
        });
      },
      error: (err) => {
        console.error('❌ Error al registrar salida:', err);
        this.cargandoQR = false;
      }
    });
  }

  /** 2️⃣ Completar pago manualmente */
  private marcarPagoCompletado(): void {
    if (!this.pagoId) return;

    this.pagoService.completarPago(this.pagoId).subscribe({
      next: () => {
        console.log('✅ Pago completado correctamente');
        this.dialogRef.close({ confirmado: true });
      },
      error: (err) => console.error('❌ Error al completar pago:', err)
    });
  }

  /** 3️⃣ Confirmar y cerrar ticket (solo efectivo) */
  private cerrarConEfectivo(): void {
    const metodo = this.metodos.find(m => this.normalizar(m.nombre) === 'efectivo');
    if (!metodo) {
      console.error('Método Efectivo no configurado en la BD.');
      return;
    }

    this.ticketService.registrarSalida(this.data.id).subscribe({
      next: (ticketActualizado) => {
        const body = { ticketId: ticketActualizado.id, metodoPagoId: metodo.id };
        this.pagoService.crearPago(body).subscribe({
          next: () => this.dialogRef.close({ confirmado: true }),
          error: (err) => console.error('Error creando pago efectivo:', err)
        });
      },
      error: (err) => console.error('Error registrando salida:', err)
    });
  }

  /** Acción principal dinámica */
  onPrimaryAction(): void {
    const esMP = this.metodoPago === 'mercadopago';

    if (!esMP) {
      this.cerrarConEfectivo();
      return;
    }

    if (!this.qrUrl) {
      this.generarLinkMercadoPago();
      return;
    }

    this.marcarPagoCompletado();
  }
}
