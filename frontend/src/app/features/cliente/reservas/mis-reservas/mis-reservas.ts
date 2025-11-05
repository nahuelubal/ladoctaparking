import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { ReservaService } from '../../../../core/services/reserva.service';
import { ReservaDTO } from '../../../../core/models/reserva.model';

@Component({
  selector: 'app-mis-reservas',
  standalone: true,
  imports: [CommonModule, MatTableModule, MatButtonModule],
  templateUrl: './mis-reservas.html',
  styleUrls: ['./mis-reservas.css'] // 👈 array
})
export class MisReservasComponent implements OnInit {
  data = signal<ReservaDTO[]>([]);
  displayedColumns = ['id','espacioId','inicio','fin','estado','acciones'];
  usuarioId = 0; // TODO: tu userId real

  constructor(private api: ReservaService) {}

  ngOnInit(): void { this.cargar(); }

  cargar() {
    this.api.listar(this.usuarioId).subscribe(list => this.data.set(list));
  }

  cancelar(id: number) {
    this.api.cancelar(id).subscribe(_ => this.cargar());
  }
}
