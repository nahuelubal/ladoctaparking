import { Component, OnInit, computed, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSelectModule } from '@angular/material/select';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatDialog } from '@angular/material/dialog';

import { AbonoService } from '../../../core/services/abono.service';
import { PagoService } from '../../../core/services/pago.service';
import { AbonoDialogComponent } from '../abono-dialog/abono-dialog';

export interface Abono {
  id: number;
  usuarioId: number;
  espacioId: number;
  tipoVehiculoId: number;
  tarifaId: number;
  patente: string;
  fechaInicio: string;
  fechaFin: string;
  estado: 'ACTIVO' | 'CANCELADO' | 'VENCIDO';
  pagado: boolean;
  espacio: string;
  montoMensual: number;
}

type EstadoFiltro = 'TODOS' | 'ACTIVO' | 'VENCIDO' | 'CANCELADO';

@Component({
  selector: 'app-abono-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatButtonModule,
    MatIconModule,
    MatSelectModule,
    MatTooltipModule
  ],
  templateUrl: './abonos.html',
  styleUrls: ['./abonos.css']
})
export class AbonosComponent implements OnInit {

  abonos = signal<Abono[]>([]);
  filtroEstado: EstadoFiltro = 'TODOS';
  loading = false;

  constructor(
    private abonoService: AbonoService,
    private pagoService: PagoService,
    private dialog: MatDialog
  ) {}

  ngOnInit(): void {
    this.cargarAbonos();
  }

  // ============================
  //  Utils
  // ============================
  private getUsuarioId(): number {
    const id = Number(localStorage.getItem('idUsuario'));
    return isNaN(id) ? 0 : id;
  }

  // ============================
  //  Carga de abonos
  // ============================
  cargarAbonos(): void {
    this.loading = true;

    const usuarioId = this.getUsuarioId();
    if (!usuarioId) {
      this.abonos.set([]);
      this.loading = false;
      return;
    }

    const estado = this.filtroEstado !== 'TODOS' ? this.filtroEstado : undefined;

    const obs = estado
      ? this.abonoService.getByUsuarioYEstado(usuarioId, estado)
      : this.abonoService.getAll(usuarioId);

    obs.subscribe({
      next: (lista: Abono[]) => {
        const ordenados = [...lista].sort((a, b) => {
          if (a.estado === 'ACTIVO' && b.estado !== 'ACTIVO') return -1;
          if (a.estado !== 'ACTIVO' && b.estado === 'ACTIVO') return 1;
          return new Date(b.fechaFin).getTime() - new Date(a.fechaFin).getTime();
        });
        this.abonos.set(ordenados);
        this.loading = false;
      },
      error: () => {
        this.abonos.set([]);
        this.loading = false;
      }
    });
  }

  // ============================
  //  Crear / Cancelar
  // ============================
  abrirDialogoNuevoAbono(): void {
    const dialogRef = this.dialog.open(AbonoDialogComponent, { width: '500px' });

    dialogRef.afterClosed().subscribe((resultado) => {
      if (resultado) this.cargarAbonos();
    });
  }

  cancelar(abono: Abono): void {
    if (confirm(`¿Seguro deseas cancelar el abono de la patente ${abono.patente}?`)) {
      this.abonoService.cancelar(abono.id).subscribe({
        next: () => this.cargarAbonos(),
        error: (err) => console.error('Error al cancelar abono', err)
      });
    }
  }

  // ============================
  //  Vehículo (icono / nombre)
  // ============================
  getVehiculoNombre(id: number): string {
    return id === 1 ? 'Auto' : id === 2 ? 'Moto' : 'Camioneta';
  }

  getVehiculoIcon(id: number): string {
    return id === 1 ? 'directions_car' : id === 2 ? 'two_wheeler' : 'airport_shuttle';
  }

  // ============================
  //  Pago / Renovación
  // ============================
  realizarPago(abono: Abono): void {
    const metodoPagoId = 2;
    localStorage.setItem('abonoEnPago', abono.id.toString());

    this.pagoService.crearPagoAbono(abono.id, metodoPagoId).subscribe({
      next: (pago) => pago.qrUrl ? window.open(pago.qrUrl, '_blank') : alert('Error al generar el link de pago.'),
      error: (err) => console.error('Error al realizar pago', err)
    });
  }

  puedeRenovar(abono: Abono): boolean {
    if (!abono.pagado) return false;

    const hoy = new Date();
    const fechaFin = new Date(abono.fechaFin);
    hoy.setHours(0, 0, 0, 0);
    fechaFin.setHours(0, 0, 0, 0);

    const diff = (fechaFin.getTime() - hoy.getTime()) / (1000 * 60 * 60 * 24);

    const vencido = fechaFin < hoy;
    const cerca = !vencido && diff <= 7;

    return vencido || cerca;
  }

  diasParaVencer(abono: Abono): number {
    const hoy = new Date();
    const fechaFin = new Date(abono.fechaFin);
    hoy.setHours(0, 0, 0, 0);
    fechaFin.setHours(0, 0, 0, 0);

    const diff = (fechaFin.getTime() - hoy.getTime()) / (1000 * 60 * 60 * 24);
    return Math.max(0, Math.ceil(diff));
  }

  puedeCancelar(abono: Abono): boolean {
    if (abono.estado !== 'ACTIVO') return false;
    if (abono.pagado) return false;

    const hoy = new Date();
    const inicio = new Date(abono.fechaInicio);
    hoy.setHours(0, 0, 0, 0);
    inicio.setHours(0, 0, 0, 0);

    const limite = new Date(inicio);
    limite.setDate(limite.getDate() + 5);

    return hoy < limite;
  }

  abonosFiltrados = computed(() => this.abonos());
}
