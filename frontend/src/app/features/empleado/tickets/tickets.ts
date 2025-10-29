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
import { SalidaDialog } from '../salida-dialog/salida-dialog';
import { TarifaService } from '../../../core/services/tarifa.service';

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
  tickets: any[] = [];
  filteredTickets: any[] = [];
  tarifas: any[] = [];

  constructor(
    private fb: FormBuilder,
    private ticketService: TicketService,
    private dialog: MatDialog,
    private tarifaService: TarifaService
  ) {}

  ngOnInit() {
    this.form = this.fb.group({
      searchType: ['id'],
      searchTerm: [''],
      status: ['all']
    });

    this.cargarTickets();

    this.form.valueChanges.subscribe(() => this.filtrarTickets());

    this.tarifaService.getTarifas().subscribe({
      next: (t) => (this.tarifas = t),
      error: (e) => console.error('Error al obtener tarifas activas', e)
    });
  }

  cargarTickets() {
    this.ticketService.getAllTickets(true).subscribe({
      next: (data) => {
        this.tickets = data;
        this.filteredTickets = data;
      },
      error: (err) => console.error('Error al cargar tickets', err)
    });
  }

  filtrarTickets() {
    const { searchType, searchTerm, status } = this.form.value;
    const term = searchTerm.trim().toUpperCase(); // 🔹 forzamos mayúsculas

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
          next: (resp) => {
            // 🔹 si devuelve array lo dejamos, si devuelve objeto lo envolvemos
            this.filteredTickets = Array.isArray(resp) ? resp : [resp];
          },
          error: () => this.filteredTickets = []
        });
      }
      return;
    }

    // 🔹 Filtros por estado
    switch (status) {
      case 'all':
        this.ticketService.getAllTickets(true).subscribe((data) => this.filteredTickets = data);
        break;
      case 'ACTIVO':
        this.ticketService.getActivos().subscribe((data) => this.filteredTickets = data);
        break;
      case 'PAGADO':
        this.ticketService.getPagados().subscribe((data) => this.filteredTickets = data);
        break;
      case 'CANCELADO':
        this.ticketService.getCancelados().subscribe((data) => this.filteredTickets = data);
        break;
      case 'PENDIENTE_PAGO':
        this.ticketService.getPendientesPago().subscribe((data) => this.filteredTickets = data);
        break;
    }
  }

  abrirDialogSalida(ticket: any) {
    const dialogRef = this.dialog.open(SalidaDialog, {
      width: '550px',
      data: ticket,
      autoFocus: false,
      panelClass: 'dialog-rounded'
    });

    dialogRef.afterClosed().subscribe((result) => {
      if (result?.confirmado) {
        this.cargarTickets();
      }
    });
  }

  cancelarTicket(ticket: any) {
    const estado = ticket.estado;
    const entrada = new Date(ticket.horaEntrada);
    const ahora = new Date();
    const minutos = (ahora.getTime() - entrada.getTime()) / 60000;

    if (estado === 'PENDIENTE_PAGO') {
      alert('⛔ No se puede cancelar un ticket con pago pendiente.');
      return;
    }

    if (minutos > 30) {
      alert('⏰ No se puede cancelar un ticket después de 30 minutos de generado.');
      return;
    }

    if (confirm('¿Seguro que querés cancelar este ticket?')) {
      this.ticketService.cancelar(ticket.id).subscribe({
        next: () => {
          alert('✅ Ticket cancelado correctamente.');
          this.cargarTickets();
        },
        error: (err) => console.error('❌ Error al cancelar ticket:', err)
      });
    }
  }

  calcularDuracion(entrada: string, salida?: string): string {
    const start = new Date(entrada);
    const end = salida ? new Date(salida) : new Date();
    const horas = Math.ceil((end.getTime() - start.getTime()) / (1000 * 60 * 60));
    return `${horas}h`;
  }

  calcularMonto(ticket: any): number {
    if (!ticket || !ticket.horaEntrada || !ticket.tipoVehiculo) return 0;

    const entrada = new Date(ticket.horaEntrada);
    const salida = new Date(ticket.horaSalida ?? new Date());
    const diffHoras = Math.max(1, Math.ceil((salida.getTime() - entrada.getTime()) / (1000 * 60 * 60)));

    const tipoNombre =
      typeof ticket.tipoVehiculo === 'string'
        ? ticket.tipoVehiculo.toLowerCase()
        : ticket.tipoVehiculo?.nombre?.toLowerCase() ?? '';

    const tarifa = this.tarifas.find(
      (t) => t?.tipoVehiculo?.nombre?.toLowerCase() === tipoNombre
    );

    return tarifa ? diffHoras * tarifa.montoPorHora : 0;
  }
  
}
