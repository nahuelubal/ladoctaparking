import { Component, Inject, OnInit } from '@angular/core';
import { DatePipe } from '@angular/common';
import { MAT_DIALOG_DATA, MatDialogRef, MatDialogActions, MatDialogContent } from '@angular/material/dialog';
import { MatIcon } from "@angular/material/icon";
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { PagoService } from '../../../core/services/pago.service';
import { TicketService } from '../../../core/services/ticket.service';
import { TarifaService } from '../../../core/services/tarifa.service';
import { of } from 'rxjs';

@Component({
  selector: 'app-procesar-salida-dialog',
  templateUrl: './salida-dialog.html',
  styleUrls: ['./salida-dialog.css'],
  imports: [MatDialogActions, MatDialogContent, DatePipe, MatIcon, MatProgressSpinnerModule]
})
export class SalidaDialog implements OnInit {

  metodoPago: string = 'efectivo';
  qrUrl: string | null = null;
  qrBase64: string | null = null;
  alias: string | null = null;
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
    // 🔹 Obtener tarifas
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
        if (this.data.estado === 'PENDIENTE_PAGO' && this.data.montoTotal) {
          this.data.horaSalida = new Date(this.data.horaSalida);
        } else {
          this.data.montoTotal = this.calcularMonto(this.data);
          this.data.horaSalida = this.horaSalidaPreview;
        }
      }
    });

    // 🔹 Obtener métodos de pago
    this.pagoService.getMetodos().subscribe(m => {
      this.metodos = m;
    });

    if (this.data.estado === 'PENDIENTE_PAGO') {
      this.metodoPago = 'mercadopago';

      this.pagoService.obtenerPorTicket(this.data.id).subscribe({
        next: (pagos) => {
          if (pagos && pagos.length > 0) {
            const pago = pagos[0];
            this.pagoId = pago.id;
            this.qrUrl = pago.qrUrl || null;
            this.qrBase64 = pago.qrBase64 ? `data:image/png;base64,${pago.qrBase64}` : null;
            this.alias = pago.alias || null;
          } else {
            console.warn('⚠️ No se encontró un pago pendiente para este ticket.');
          }
        },
        error: (err) => console.error('❌ Error al obtener pago pendiente:', err)
      });
    }
  }

  // ==========================
  // UTILIDADES
  // ==========================

  private normalizar(nombre: string): string {
    return nombre.toLowerCase().replace(/\s+/g, '');
  }

  /** 👉 NUEVO: ventana externa para el cliente con el QR */
  private abrirVentanaQr(pago: any): void {
    const win = window.open('', '_blank');
    if (!win) {
      console.error('❌ No se pudo abrir la ventana para el QR (pop-up bloqueado).');
      return;
    }

    const qrSrc = pago.qrBase64
      ? `data:image/png;base64,${pago.qrBase64}`
      : (pago.qrUrl ?? '');

    const alias = pago.alias ?? '';

    win.document.write(`
      <html>
        <head>
          <title>Pago con QR - La Docta Parking</title>
          <meta charset="UTF-8" />
          <meta name="viewport" content="width=device-width, initial-scale=1" />
          <style>
            body {
              margin: 0;
              font-family: system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
              background: #0f172a;
              color: #e5e7eb;
              display: flex;
              align-items: center;
              justify-content: center;
              min-height: 100vh;
            }
            .wrapper {
              text-align: center;
              padding: 24px 20px;
              background: #020617;
              border-radius: 16px;
              box-shadow: 0 20px 40px rgba(0,0,0,0.6);
              max-width: 360px;
              width: 100%;
            }
            h1 {
              font-size: 1.3rem;
              margin-bottom: 4px;
            }
            .sub {
              font-size: 0.9rem;
              color: #9ca3af;
              margin-bottom: 16px;
            }
            .qr-box {
              background: #020617;
              border-radius: 12px;
              padding: 12px;
              margin-bottom: 12px;
            }
            .qr-box img {
              width: 260px;
              height: 260px;
              border-radius: 8px;
              background: white;
            }
            .alias {
              margin-top: 8px;
              font-size: 0.95rem;
            }
            .alias span {
              font-weight: 600;
              color: #38bdf8;
            }
            .link-btn {
              display: inline-block;
              margin-top: 14px;
              padding: 8px 16px;
              border-radius: 999px;
              background: #2563eb;
              color: white;
              text-decoration: none;
              font-size: 0.9rem;
            }
            .link-btn:hover {
              background: #1d4ed8;
            }
          </style>
        </head>
        <body>
          <div class="wrapper">
            <h1>Pagá con Mercado Pago</h1>
            <p class="sub">Escaneá el código desde tu app para completar el pago.</p>

            <div class="qr-box">
              ${
                pago.qrBase64
                  ? `<img src="${qrSrc}" alt="QR de pago" />`
                  : (pago.qrUrl
                      ? `<a href="${pago.qrUrl}" target="_blank" class="link-btn">Abrir enlace de pago</a>`
                      : '<p>No se pudo generar el QR.</p>'
                    )
              }
            </div>

            ${
              alias
                ? `<p class="alias">Alias: <span>${alias}</span></p>`
                : ''
            }
          </div>
        </body>
      </html>
    `);

    win.document.close();
    win.focus();
  }

  /** Cambiar método de pago */
  cambiarMetodo(nombre: string): void {
    this.metodoPago = this.normalizar(nombre);
    this.qrUrl = null;
    this.qrBase64 = null;
    this.alias = null;
    this.pagoId = null;
  }

  calcularMonto(ticket: any): number {
    if (!ticket || !ticket.horaEntrada || !this.tarifaActual) return 0;

    const entrada = new Date(ticket.horaEntrada);
    const salida = new Date(this.data.horaSalida || this.horaSalidaPreview);
    const diffHoras = Math.max(1, Math.ceil((salida.getTime() - entrada.getTime()) / (1000 * 60 * 60)));
    return diffHoras * this.tarifaActual.montoPorHora;
  }

  calcularDuracion(entrada: string, salida: any): string {
    const start = new Date(entrada);
    const end = new Date(salida);
    const diff = Math.abs(end.getTime() - start.getTime());
    const horas = Math.ceil(diff / (1000 * 60 * 60));
    return `${horas}h`;
  }

  cancelar(): void {
    this.dialogRef.close({ confirmado: false });
  }

  // ==========================
  // FLUJO DE PAGOS
  // ==========================

  /** 1️⃣ Generar enlace o QR de pago con MP */
  public generarLinkMercadoPago(): void {
    this.cargandoQR = true;

    const registrarSalida$ = (this.data.estado === 'ACTIVO')
      ? this.ticketService.registrarSalida(this.data.id)
      : of(this.data);

    registrarSalida$.subscribe({
      next: (ticketActualizado) => {
        if (ticketActualizado.horaSalida)
          ticketActualizado.horaSalida = new Date(ticketActualizado.horaSalida);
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
            this.qrUrl = pago.qrUrl || null;
            this.qrBase64 = pago.qrBase64 ? `data:image/png;base64,${pago.qrBase64}` : null;
            this.alias = pago.alias || null;
            this.cargandoQR = false;

            // 👉 Nuevo: abrir pantalla externa con el QR para el cliente
            this.abrirVentanaQr(pago);

            // (Opcional) seguir dejando este comportamiento:
            if (this.qrUrl && !this.qrBase64) {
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

  public marcarPagoCompletado(): void {
    if (!this.pagoId) return;

    this.pagoService.completarPago(this.pagoId).subscribe({
      next: () => {
        console.log('✅ Pago completado correctamente');
        this.dialogRef.close({ confirmado: true });
      },
      error: (err) => console.error('❌ Error al completar pago:', err)
    });
  }

  public cerrarConEfectivo(): void {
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
}
