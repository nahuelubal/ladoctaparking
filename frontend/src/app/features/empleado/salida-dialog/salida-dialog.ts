import { Component, Inject, OnInit } from '@angular/core';
import { DatePipe } from '@angular/common';
import { MAT_DIALOG_DATA, MatDialogRef, MatDialogActions, MatDialogContent } from '@angular/material/dialog';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser';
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
  metodoPago: string = '';
  qrUrl: SafeResourceUrl | null = null;
  cargandoQR = false;
  tarifas: any[] = [];
  metodos: any[] = [];

  constructor(
    public dialogRef: MatDialogRef<SalidaDialog>,
    @Inject(MAT_DIALOG_DATA) public data: any,
    private sanitizer: DomSanitizer,
    private pagoService: PagoService,
    private ticketService: TicketService,
    private tarifaService: TarifaService
  ) {}

  ngOnInit(): void {
    this.tarifaService.getTarifas().subscribe(t => this.tarifas = t);
    this.pagoService.getMetodos().subscribe(m => {
      this.metodos = m;
      this.metodoPago = this.metodos.find(x => x.nombre === 'Efectivo')?.nombre || '';
    });
  }

  /** ✅ Selecciona el método de pago */
  cambiarMetodo(nombre: string): void {
    this.metodoPago = nombre;
    if (nombre === 'Mercado Pago') {
      this.generarPagoMercadoPago();
    } else {
      this.qrUrl = null; // limpiar QR si vuelve a efectivo
    }
  }

  /** ✅ Calcula el monto a pagar según la tarifa del vehículo */
  calcularMonto(): number {
    const entrada = new Date(this.data.horaEntrada);
    const salida = new Date(this.data.horaSalida ?? new Date());
    const diffHoras = Math.max(1, Math.ceil((salida.getTime() - entrada.getTime()) / (1000 * 60 * 60)));

    const tarifa = this.tarifas.find(t => t.tipoVehiculo === this.data.tipoVehiculo);
    return tarifa ? diffHoras * tarifa.montoPorHora : 0;
  }

  /** ✅ Genera link/QR de Mercado Pago */
  generarPagoMercadoPago(): void {
    this.cargandoQR = true;
    const metodo = this.metodos.find(m => m.nombre === 'Mercado Pago');
    const body = {
      ticketId: this.data.id,
      metodoPagoId: metodo?.id,
      monto: this.calcularMonto()
    };

    this.pagoService.crearPago(body).subscribe({
      next: (pago) => {
        this.qrUrl = this.sanitizer.bypassSecurityTrustResourceUrl(pago.qrUrl);
        this.cargandoQR = false;
      },
      error: (err) => {
        console.error('Error al generar pago:', err);
        this.cargandoQR = false;
      }
    });
  }

  /** ✅ Confirmar pago y cierre del ticket */
  confirmar(): void {
    const metodo = this.metodos.find(m => m.nombre === this.metodoPago);
    const body = {
      ticketId: this.data.id,
      metodoPagoId: metodo?.id,
      monto: this.calcularMonto()
    };

    if (this.metodoPago === 'Efectivo') {
      this.pagoService.crearPago(body).subscribe({
        next: () => {
          this.ticketService.registrarSalida(this.data.id).subscribe({
            next: () => this.dialogRef.close({ confirmado: true }),
            error: (err) => console.error('Error al registrar salida:', err)
          });
        },
        error: (err) => console.error('Error al crear pago efectivo:', err)
      });
    } else {
      this.generarPagoMercadoPago();
    }
  }

  cancelar(): void {
    this.dialogRef.close({ confirmado: false });
  }

  /** ✅ Calcula duración entre hora de entrada y salida */
  calcularDuracion(entrada: string, salida?: string): string {
    const start = new Date(entrada);
    const end = salida ? new Date(salida) : new Date();
    const horas = Math.ceil((end.getTime() - start.getTime()) / (1000 * 60 * 60));
    return `${horas}h`;
  }
}
