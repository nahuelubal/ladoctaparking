import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTabsModule } from '@angular/material/tabs';
import { NuevaReservaComponent } from './nueva-reserva/nueva-reserva';
import { MisReservasComponent } from './mis-reservas/mis-reservas';

@Component({
  selector: 'app-reservas',
  standalone: true,
  imports: [
    CommonModule,
    MatTabsModule,

    NuevaReservaComponent,
    MisReservasComponent
  ],
  templateUrl: './reservas.html',
  styleUrl: './reservas.css'
})
export class ReservasComponent {}
