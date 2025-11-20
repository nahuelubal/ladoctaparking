import {Component, OnDestroy, OnInit, signal} from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { ReservaService } from '../../../../core/services/reserva.service';
import { ReservaDTO } from '../../../../core/models/reserva.model';
import { TokenserviceService } from '../../../../core/services/tokenservice.service';
import {Subscription} from 'rxjs';

@Component({
  selector: 'app-mis-reservas',
  standalone: true,
  imports: [CommonModule, MatTableModule, MatButtonModule],
  templateUrl: './mis-reservas.html',
  styleUrls: ['./mis-reservas.css']
})
export class MisReservasComponent implements OnInit, OnDestroy {
  data = signal<ReservaDTO[]>([]);
  displayedColumns = ['id','patente','espacioId','inicio','fin','estado','acciones']; // 👈 agregado 'patente'
  usuarioId = 0;
  private sub = new Subscription();

  constructor(
    private api: ReservaService,
    private tokenService: TokenserviceService
  ) {}

  ngOnInit(): void {
    this.usuarioId = this.tokenService.getUserId?.() ?? 0;
    if (this.usuarioId > 0) this.cargar();

    // 👇 cuando alguien crea/cancela, refresco
    this.sub.add(
      this.api.changes$.subscribe(_ => this.cargar())
    );
  }

  ngOnDestroy(): void { this.sub.unsubscribe(); }

  cargar() {
    this.api.listar(this.usuarioId).subscribe({
      next: list => this.data.set(list),
      error: err => console.error('Error cargando reservas:', err)
    });
  }

  cancelar(id: number) {
    if (!confirm('¿Seguro que querés cancelar esta reserva?')) return;
    this.api.cancelar(id).subscribe({
      next: () => {/* el refresh ya lo hace changes$ */},
      error: err => console.error('Error al cancelar reserva:', err)
    });
  }
}
