import { Component, OnInit, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTooltipModule } from '@angular/material/tooltip';

import { EspacioService, MapaEspaciosResponse, EspacioDTO } from '../../../core/services/espacio.service';

type FiltroEstado = 'TODOS' | 'LIBRE' | 'OCUPADO' | 'RESERVADO' | 'MANTENIMIENTO';

@Component({
  selector: 'app-mapa-parking',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatButtonModule, MatIconModule, MatTooltipModule],
  templateUrl: './mapa-parking.html',
  styleUrls: ['./mapa-parking.css']
})
export class MapaParkingComponent implements OnInit {

  loading = signal(false);
  filtro = signal<FiltroEstado>('TODOS');
  data = signal<MapaEspaciosResponse | null>(null);

  // Lista visible según filtro
  visibles = computed<EspacioDTO[]>(() => {
    const d = this.data();
    if (!d) return [];
    switch (this.filtro()) {
      case 'LIBRE': return d.freeSpaces ?? [];
      case 'OCUPADO': return d.occupiedSpaces ?? [];
      case 'RESERVADO': return d.reservedSpaces ?? [];
      case 'MANTENIMIENTO': return (d.allSpaces ?? []).filter(e => e.estado === 'MANTENIMIENTO');
      default: return d.allSpaces ?? [];
    }
  });

  // Totales para leyenda (todas con null-safe)
  totalLibres = computed(() => {
    const d = this.data();
    return d ? (d.freeSpaces?.length ?? 0) : 0;
  });

  totalOcupados = computed(() => {
    const d = this.data();
    return d ? (d.occupiedSpaces?.length ?? 0) : 0;
  });

  totalReservados = computed(() => {
    const d = this.data();
    return d ? (d.reservedSpaces?.length ?? 0) : 0;
  });

  totalMantenimiento = computed(() => {
    const d = this.data();
    if (!d) return 0;
    const all = d.allSpaces ?? [];
    return all.filter(e => e.estado === 'MANTENIMIENTO').length;
  });

  total = computed(() => {
    const d = this.data();
    return d ? (d.allSpaces?.length ?? 0) : 0;
  });

  constructor(private api: EspacioService) {}

  ngOnInit(): void {
    this.cargar();
  }

  cargar() {
    this.loading.set(true);
    this.api.getMapa().subscribe({
      next: (res) => {
        const ord = (arr: EspacioDTO[] | undefined) =>
          (arr ?? []).slice().sort((a, b) => a.codigo.localeCompare(b.codigo));

        this.data.set({
          allSpaces: ord(res.allSpaces),
          freeSpaces: ord(res.freeSpaces),
          occupiedSpaces: ord(res.occupiedSpaces),
          reservedSpaces: ord(res.reservedSpaces)
        });

        this.loading.set(false);
      },
      error: (err) => {
        console.error('❌ Error cargando mapa espacios:', err);
        this.loading.set(false);
        this.data.set({ allSpaces: [], freeSpaces: [], occupiedSpaces: [], reservedSpaces: [] });
      }
    });
  }

  setFiltro(f: FiltroEstado) {
    this.filtro.set(f);
  }

  // Clase por estado (básico, compatible con tus estilos)
  estadoClass(e: EspacioDTO): string {
    switch (e.estado) {
      case 'LIBRE': return 'badge libre';
      case 'OCUPADO': return 'badge ocupado';
      case 'RESERVADO': return 'badge reservado';
      case 'MANTENIMIENTO': return 'badge mantenimiento';
      default: return 'badge';
    }
  }

  estadoLabel(e: EspacioDTO): string {
    switch (e.estado) {
      case 'LIBRE': return 'Libre';
      case 'OCUPADO': return 'Ocupado';
      case 'RESERVADO': return 'Reservado';
      case 'MANTENIMIENTO': return 'En mantenimiento';
      default: return e.estado;
    }
  }
}

