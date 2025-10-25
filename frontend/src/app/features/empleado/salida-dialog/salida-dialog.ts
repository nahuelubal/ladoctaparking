import { Component, Inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { MAT_DIALOG_DATA, MatDialogRef, MatDialogActions, MatDialogContent } from '@angular/material/dialog';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser';
import { HttpClient } from '@angular/common/http';
import { MatIcon } from "@angular/material/icon";
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

@Component({
  selector: 'app-procesar-salida-dialog',
  templateUrl: './salida-dialog.html',
  styleUrls: ['./salida-dialog.css'],
  imports: [MatDialogActions, MatDialogContent, DatePipe, MatIcon,MatProgressSpinnerModule]
})
export class SalidaDialog {
  metodoPago: 'efectivo' | 'mercadopago' = 'efectivo';
  qrUrl: SafeResourceUrl | null = null;

  constructor(
    public dialogRef: MatDialogRef<SalidaDialog>,
    @Inject(MAT_DIALOG_DATA) public data: any,
    private sanitizer: DomSanitizer,
    private http: HttpClient
  ) {}

  ngOnInit(): void {
    if (this.metodoPago === 'mercadopago') {
    //  this.generarQr();
    }
  }

  cambiarMetodo(metodo: 'efectivo' | 'mercadopago'): void {
    this.metodoPago = metodo;
    //if (metodo === 'mercadopago') this.generarQr();
  }

  calcularMonto(): number {
    const entrada = new Date(this.data.horaEntrada);
    const salida = new Date(this.data.horaSalida ?? new Date());
    const diffHoras = Math.max(1, Math.ceil((salida.getTime() - entrada.getTime()) / (1000 * 60 * 60)));

    const tarifas: any = { Auto: 150, Moto: 80, Camioneta: 200 };
    const tarifa = tarifas[this.data.tipoVehiculo] || tarifas.Auto;

    return diffHoras * tarifa;
  }

  /*generarQr(): void {
    // 🔹 Ajustá esta URL según tu backend de Mercado Pago
    const url = `http://localhost:8080/api/pagos/generar-qr/${this.data.id}`;
    this.http.get(url, { responseType: 'text' }).subscribe({
      next: (base64Image) => {
        this.qrUrl = this.sanitizer.bypassSecurityTrustResourceUrl(`data:image/png;base64,${base64Image}`);
      },
      error: () => {
        this.qrUrl = null;
      }
    });
  }*/

  confirmar(): void {
    this.dialogRef.close({
      metodoPago: this.metodoPago,
      monto: this.calcularMonto(),
      confirmado: true
    });
  }

  cancelar(): void {
    this.dialogRef.close({ confirmado: false });
  }
  calcularDuracion(entrada: string, salida?: string): string {
  const start = new Date(entrada);
  const end = salida ? new Date(salida) : new Date();
  const horas = Math.ceil((end.getTime() - start.getTime()) / (1000 * 60 * 60));
  return `${horas}h`;
  }
}
