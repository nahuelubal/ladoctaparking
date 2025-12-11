import { Component, Inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { CommonModule } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-ticket-salida-dialog',
  standalone: true,
  imports: [CommonModule, MatButtonModule, MatIconModule],
  templateUrl: './ticket-salida-info.html',
  styleUrls: ['./ticket-salida-info.css']
})
export class TicketSalidaDialogComponent {
  constructor(
    @Inject(MAT_DIALOG_DATA) public data: any,
    private dialogRef: MatDialogRef<TicketSalidaDialogComponent>
  ) {}

  imprimirTicket(): void {
    setTimeout(() => window.print(), 300);
  }

  cerrarDialogo(): void {
    this.dialogRef.close();
  }

  calcularDuracion(entrada: string, salida: string): string {
    const start = new Date(entrada);
    const end = new Date(salida);
    const diffMs = end.getTime() - start.getTime();
    const horas = Math.max(1, Math.ceil(diffMs / (1000 * 60 * 60)));
    return `${horas}h`;
  }
}
