import { Component, Inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { CommonModule } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-ticket-dialog',
  standalone: true,
  imports: [CommonModule, MatButtonModule, MatIconModule],
  templateUrl: './ticket-dialog.html',
  styleUrls: ['./ticket-dialog.css']
})
export class TicketDialogComponent {
  constructor(
    @Inject(MAT_DIALOG_DATA) public data: any,
    private dialogRef: MatDialogRef<TicketDialogComponent>
  ) {}

  imprimirTicket(): void {
    setTimeout(() => window.print(), 300);
  }

  cerrarDialogo() {
    this.dialogRef.close();
  }
}
