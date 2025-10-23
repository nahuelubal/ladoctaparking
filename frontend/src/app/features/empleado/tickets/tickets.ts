import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatSelectModule } from '@angular/material/select';
import { MatInputModule } from '@angular/material/input';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatTabsModule } from '@angular/material/tabs';
import { TicketService } from '../../../core/services/ticket.service';
import { PagoService } from '../../../core/services/pago.service';

export interface Ticket {
  id: string;
  uniqueCode: string;
  licensePlate: string;
  vehicleType: string;
  parkingSpace: string;
  entryTime: string;
  exitTime?: string;
  amount?: number;
  status: 'ACTIVO' | 'PAGADO' | 'CERRADO';
}

@Component({
  selector: 'app-ticket-buscar',
  standalone: true,
  templateUrl: './tickets.html',
  styleUrls: ['./tickets.css'],
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    MatCardModule,
    MatSelectModule,
    MatInputModule,
    MatIconModule,
    MatButtonModule,
    MatDialogModule,
    MatTabsModule
  ]
})
export class TicketBuscarComponent implements OnInit {
  form!: FormGroup;
  tickets: Ticket[] = [];
  filteredTickets: Ticket[] = [];

  constructor(
    private fb: FormBuilder,
    private ticketService: TicketService,
    private pagoService: PagoService,
    private dialog: MatDialog
  ) {}

  ngOnInit() {
    this.form = this.fb.group({
      searchType: ['id'],
      searchTerm: [''],
      status: ['all']
    });
/*
    this.cargarTickets();

    this.form.valueChanges.subscribe(() => {
      this.filtrarTickets();
    });
  }

  cargarTickets() {
    this.ticketService.getTickets().subscribe({
      next: (data) => {
        this.tickets = data;
        this.filteredTickets = data;
      },
      error: (err) => console.error('Error al cargar tickets', err)
    });
  }

  filtrarTickets() {
    const { searchType, searchTerm, status } = this.form.value;

    this.filteredTickets = this.tickets.filter((t) => {
      const term = searchTerm.toLowerCase();
      const matchesType =
        searchType === 'id'
          ? t.id.toLowerCase().includes(term)
          : searchType === 'code'
          ? t.uniqueCode.toLowerCase().includes(term)
          : t.licensePlate.toLowerCase().includes(term);

      const matchesStatus = status === 'all' || t.status === status;
      return matchesType && matchesStatus;
    });
  }

  abrirDialogSalida(ticket: Ticket) {
    this.dialog.open(TicketSalidaDialogComponent, {
      width: '600px',
      data: ticket
    });
  }

  calcularDuracion(entrada: string, salida?: string): string {
    const start = new Date(entrada);
    const end = salida ? new Date(salida) : new Date();
    const horas = Math.ceil((end.getTime() - start.getTime()) / (1000 * 60 * 60));
    return `${horas}h`;
  }
*/
}
         //TODO: esto agregue nahuel, para la api de mercado pago
  // =============================================
  // NUEVO MÉTODO: Pagar Ticket con Mercado Pago
  // =============================================
 /*
  pagar(ticket: Ticket) {
    const pagoRequest = {
      ticketId: ticket.id,
      metodoPagoId: 2, // Mercado Pago
      monto: ticket.amount || 0
    };

    this.pagoService.crearPago(pagoRequest).subscribe({
      next: (response) => {
        if (response.qrUrl) {
          window.open(response.qrUrl, '_blank'); // abre Checkout Pro
        } else {
          alert('Pago registrado correctamente (efectivo)');
        }
      },
      error: (err) => {
        console.error('Error generando el pago', err);
        alert('No se pudo generar el pago.');
      }
    });
  }
     */
}
