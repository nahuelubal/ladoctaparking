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
import { SalidaDialog } from '../salida-dialog/salida-dialog';

export interface Ticket {
  id: number;
  codigoUnico: string;
  patente: string;
  tipoVehiculo: string;
  espacioCodigo: string;
  horaEntrada: string;
  horaSalida?: string;
  montoTotal?: number;
  estado: 'ACTIVO' | 'PAGADO' | 'CANCELADO';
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

  this.cargarTickets();

  this.form.valueChanges.subscribe(() => {
    this.filtrarTickets();
  });
}

  cargarTickets() {
    this.ticketService.getAllTickets().subscribe({
      next: (data) => {
        this.tickets = data;
        this.filteredTickets = data;
      },
      error: (err) => console.error('Error al cargar tickets', err)
    });
  }

  filtrarTickets() {
  const { searchType, searchTerm, status } = this.form.value;
  const term = searchTerm.trim();

  if (term) {
    if (searchType === 'id') {
      this.ticketService.buscarPorId(Number(term)).subscribe({
        next: (ticket) => this.filteredTickets = ticket ? [ticket] : [],
        error: () => this.filteredTickets = []
      });
    } else if (searchType === 'codigo') {
      this.ticketService.buscarPorCodigo(term).subscribe({
        next: (ticket) => this.filteredTickets = ticket ? [ticket] : [],
        error: () => this.filteredTickets = []
      });
    } else if (searchType === 'patente') {
      this.ticketService.buscarPorPatente(term).subscribe({
        next: (tickets) => this.filteredTickets = tickets ?? [],
        error: () => this.filteredTickets = []
      });
    }
    return;
  }

  // 🔹 Filtros por estado
  switch (status) {
    case 'all':
      this.ticketService.getAllTickets().subscribe(data => this.filteredTickets = data);
      break;
    case 'ACTIVO':
      this.ticketService.getActivos().subscribe(data => this.filteredTickets = data);
      break;
    case 'PAGADO':
      this.ticketService.getPagados().subscribe(data => this.filteredTickets = data);
      break;
    case 'CANCELADO':
      this.ticketService.getCancelados().subscribe(data => this.filteredTickets = data);
      break;
    }
  }
  calcularDuracion(entrada: string, salida?: string): string {
  const start = new Date(entrada);
  const end = salida ? new Date(salida) : new Date();
  const horas = Math.ceil((end.getTime() - start.getTime()) / (1000 * 60 * 60));
  return `${horas}h`;
  }

  abrirDialogSalida(ticket: any) {
    const dialogRef = this.dialog.open(SalidaDialog, {
      width: '550px',
      data: ticket,
      autoFocus: false,
      panelClass: 'dialog-rounded'
    });

    dialogRef.afterClosed().subscribe(result => {
      if (result?.confirmado) {
        console.log('Ticket cerrado:', result);
        // 🔹 Podés agregar llamada al backend aquí
      }
    });
  }
  calcularMonto(ticket: any): number {
  if (!ticket || !ticket.horaEntrada) return 0;

  const ahora = ticket.horaSalida ? new Date(ticket.horaSalida) : new Date();
  const entrada = new Date(ticket.horaEntrada);

  // Diferencia en horas redondeada hacia arriba (mínimo 1h)
  const diffHoras = Math.max(
    1,
    Math.ceil((ahora.getTime() - entrada.getTime()) / (1000 * 60 * 60))
  );

  // Tarifas por tipo de vehículo (puedes ajustarlas)
  const TARIFAS = {
    Auto: 150,
    Moto: 80,
    Camioneta: 200
  };

  const tarifa = TARIFAS.Auto;
  return diffHoras * tarifa;
}

}
