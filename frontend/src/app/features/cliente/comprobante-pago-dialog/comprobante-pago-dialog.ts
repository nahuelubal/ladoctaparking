import { Component, Inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { Pago } from '../historial-pagos/historial-pagos';

@Component({
  selector: 'app-pago-comprobante-dialog',
  standalone: true,
  imports: [CommonModule, MatButtonModule, MatIconModule],
  templateUrl: './comprobante-pago-dialog.html',
  styleUrls: ['./comprobante-pago-dialog.css']
})
export class PagoComprobanteDialog {

  constructor(
    @Inject(MAT_DIALOG_DATA) public data: Pago,
    private dialogRef: MatDialogRef<PagoComprobanteDialog>
  ) {}

  imprimir(): void {
    setTimeout(() => window.print(), 200);
  }

  cerrar(): void {
    this.dialogRef.close();
  }

  esTicket(): boolean {
    return !!this.data.ticketId;
  }

  esAbono(): boolean {
    return !!this.data.abonoId;
  }
}
