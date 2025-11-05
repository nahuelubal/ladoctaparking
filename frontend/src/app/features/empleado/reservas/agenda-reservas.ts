import { Component, OnInit, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { ReservaService } from '../../../core/services/reserva.service';
import { ReservaDTO } from '../../../core/models/reserva.model';

@Component({
  selector: 'app-agenda-reservas',
  standalone: true,
  imports: [CommonModule, MatCardModule],
  templateUrl: './agenda-reservas.html',
  styleUrls: ['./agenda-reservas.css']
})
export class AgendaReservasComponent implements OnInit {

  // Lista completa de reservas
  all = signal<ReservaDTO[]>([]);

  // Computed signal para mostrar solo las de hoy
  hoy = computed(() => {
    const today = new Date().toISOString().slice(0, 10);
    return this.all().filter(r => r.fechaInicio.startsWith(today));
  });

  constructor(private reservaService: ReservaService) {}

  ngOnInit(): void {
    this.cargarReservas();
  }

  cargarReservas() {
    this.reservaService.listar().subscribe({
      next: (data) => this.all.set(data),
      error: (err) => console.error('Error al obtener reservas', err)
    });
  }
}
