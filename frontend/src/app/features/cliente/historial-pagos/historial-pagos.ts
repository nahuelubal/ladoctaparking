import { Component, OnInit, computed, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSelectModule } from '@angular/material/select';
import { MatTooltipModule } from '@angular/material/tooltip';

import { PagoService } from '../../../core/services/pago.service';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { PagoComprobanteDialog } from '../comprobante-pago-dialog/comprobante-pago-dialog';

export interface Pago {
  id: number;
  fechaPago: string;
  monto: number;
  estado: 'PENDIENTE' | 'COMPLETADO' | 'FALLIDO';
  metodoPago: string;
  ticketId?: number | null;
  abonoId?: number | null;

  ticketCodigo?: string;
  patente?: string;

  abonoMes?: string;
}

type FiltroEstado = 'TODOS' | 'COMPLETADO' | 'PENDIENTE' | 'FALLIDO';
type FiltroTipo = 'TODOS' | 'TICKET' | 'ABONO';

@Component({
  selector: 'app-historial-pagos',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatButtonModule,
    MatIconModule,
    MatSelectModule,
    MatTooltipModule,
    MatDialogModule          
  ],
  templateUrl: './historial-pagos.html',
  styleUrls: ['./historial-pagos.css']
})
export class HistorialPagosComponent implements OnInit {
  pagos = signal<Pago[]>([]);
  filtroEstado: FiltroEstado = 'TODOS';
  filtroTipo: FiltroTipo = 'TODOS'
  loading = false;

  constructor(private pagoService: PagoService,private dialog: MatDialog) {}

  ngOnInit() {
    this.cargarPagos();
  }

  private getUsuarioId(): number {
    return Number(localStorage.getItem('idUsuario'));
  }
  imprimirComprobante(pago: Pago) {
    this.dialog.open(PagoComprobanteDialog, {
      width: '420px',
      data: pago
    });
  }
  cargarPagos() {
    this.loading = true;
    const usuarioId = this.getUsuarioId();

    this.pagoService.getPagosByUsuario(usuarioId).subscribe({
      next: (lista) => {
        const ordenados = [...lista].sort(
          (a, b) =>
            new Date(b.fechaPago).getTime() - new Date(a.fechaPago).getTime()
        );
        this.pagos.set(ordenados);
        this.loading = false;
      },
      error: () => {
        this.pagos.set([]);
        this.loading = false;
      }
    });
  }

  pagosFiltrados = computed(() => {
    return this.pagos()
      .filter((p) =>
        this.filtroEstado === 'TODOS' ? true : p.estado === this.filtroEstado
      )
      .filter((p) => {
        if (this.filtroTipo === 'TODOS') return true;
        if (this.filtroTipo === 'TICKET') return !!p.ticketId;
        if (this.filtroTipo === 'ABONO') return !!p.abonoId;
        return true;
      });
  });
}
