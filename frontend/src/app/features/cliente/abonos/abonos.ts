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
  imports: [CommonModule, MatButtonModule, MatIconModule, MatSelectModule, MatTooltipModule, FormsModule],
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

  ngOnInit() {
    this.cargarAbonos();
  }

  private getUsuarioId(): number {
    // ✅ Si guardás el usuarioId en localStorage, lo tomamos de ahí
    // Si en algún momento solo tenés email, podés resolver el id antes y setearlo en localStorage.
    const id = Number(localStorage.getItem('idUsuario'));
    return isNaN(id) ? 0 : id;
  }

  cargarAbonos() {
    this.loading = true;

    const usuarioId = this.getUsuarioId();
    if (!usuarioId) {
      console.error('No se encontró usuarioId en localStorage');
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
        // Orden: ACTIVO primero, luego fechaFin desc
        const ordenados = [...lista].sort((a, b) => {
          if (a.estado === 'ACTIVO' && b.estado !== 'ACTIVO') return -1;
          if (a.estado !== 'ACTIVO' && b.estado === 'ACTIVO') return 1;
          return new Date(b.fechaFin).getTime() - new Date(a.fechaFin).getTime();
        });
        this.abonos.set(ordenados);
        this.loading = false;
      },
      error: (err) => {
        console.error('Error al cargar abonos', err);
        this.abonos.set([]);
        this.loading = false;
      }
    });
  }

  /** 🔹 Abre el diálogo de creación */
  abrirDialogoNuevoAbono() {
    const dialogRef = this.dialog.open(AbonoDialogComponent, { width: '500px' });
    dialogRef.afterClosed().subscribe((resultado) => {
      if (resultado) this.cargarAbonos();
    });
  }

  /** 🔹 Cancelar un abono activo */
  cancelar(abono: Abono) {
    if (confirm(`¿Seguro deseas cancelar el abono de la patente ${abono.patente}?`)) {
      this.abonoService.cancelar(abono.id).subscribe({
        next: () => this.cargarAbonos(),
        error: (err) => console.error('Error al cancelar abono', err)
      });
    }
  }

  getVehiculoNombre(id: number): string {
    switch (id) {
      case 1: return 'Auto';
      case 2: return 'Moto';
      case 3: return 'Camioneta';
      default: return 'Vehículo';
    }
  }

  getVehiculoIcon(id: number): string {
    switch (id) {
      case 1: return 'directions_car';
      case 2: return 'two_wheeler';
      case 3: return 'airport_shuttle';
      default: return 'directions_car';
    }
  }

  /** 🔹 Pago / Renovación según estado */
  realizarPago(abono: Abono) {
    const metodoPagoId = 2; // Mercado Pago
    localStorage.setItem('abonoEnPago', abono.id.toString());
    this.pagoService.crearPagoAbono(abono.id, metodoPagoId).subscribe({
      next: (pago) => {
        if (pago.qrUrl) window.location.href = pago.qrUrl;
        else alert('Error al generar el link de pago.');
      },
      error: (err) => console.error('Error al realizar pago', err)
    });
  }

  /** Mantengo el computed por si querés hacer filtros locales extra en el futuro */
  abonosFiltrados = computed(() => this.abonos());
}
mg seve