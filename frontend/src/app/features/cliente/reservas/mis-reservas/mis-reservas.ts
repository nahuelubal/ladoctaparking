import { Component, OnDestroy, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';

import { ReservaService } from '../../../../core/services/reserva.service';
import { TokenserviceService } from '../../../../core/services/tokenservice.service';
import { ReservaDTO } from '../../../../core/models/reserva.model';
import { Subscription } from 'rxjs';
import { ModificarReservaComponent } from '../modificar-reserva/modificar-reserva.component';

@Component({
  selector: 'app-mis-reservas',
  standalone: true,
  imports: [
    CommonModule,
    MatTableModule,
    MatButtonModule,
    ModificarReservaComponent
  ],
  templateUrl: './mis-reservas.html',
  styleUrls: ['./mis-reservas.css']
})
export class MisReservasComponent implements OnInit, OnDestroy {

  data = signal<ReservaDTO[]>([]);
  displayedColumns = ['id', 'patente', 'espacioId', 'inicio', 'fin', 'estado', 'acciones'];

  usuarioId = 0;
  private sub = new Subscription();

  // 🟦 Modo edición
  modoEdicion = false;
  reservaSeleccionada: ReservaDTO | null = null;

  constructor(
    private api: ReservaService,
    private tokenService: TokenserviceService
  ) {}

  ngOnInit(): void {
    this.usuarioId = this.tokenService.getUserId?.() ?? 0;
    if (this.usuarioId > 0) this.cargar();

    this.sub.add(
      this.api.changes$.subscribe(_ => this.cargar())
    );
  }

  ngOnDestroy(): void {
    this.sub.unsubscribe();
  }

  cargar() {
    this.api.listar(this.usuarioId).subscribe({
      next: list => this.data.set(list),
      error: err => console.error('Error cargando reservas:', err)
    });
  }

  cancelar(id: number) {
    if (!confirm('¿Seguro que querés cancelar esta reserva?')) return;
    this.api.cancelar(id).subscribe({
      next: () => { /* changes$ ya refresca */ },
      error: err => console.error('Error al cancelar reserva:', err)
    });
  }

  // 🔵 Entrar en modo edición
  editar(id: number) {
    const encontrada = this.data().find(r => r.id === id);
    if (!encontrada) return;
    this.reservaSeleccionada = encontrada;
    this.modoEdicion = true;
  }

  // 🔵 Salir de modo edición
  salirModoEdicion() {
    this.modoEdicion = false;
    this.reservaSeleccionada = null;
    this.cargar();
  }
}
