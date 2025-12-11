import { Component, EventEmitter, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { provideNativeDateAdapter } from '@angular/material/core';
import { MatIconModule } from "@angular/material/icon";

@Component({
  selector: 'app-calendario-disponibilidad',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatDatepickerModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule
],
  providers: [provideNativeDateAdapter()],
  templateUrl: './calendario-disponibilidad.html',
  styleUrls: ['./calendario-disponibilidad.css']
})
export class CalendarioDisponibilidadComponent implements OnInit {

  /** Fecha de inicio y fin seleccionadas */
  fechaInicio?: Date;
  fechaFin?: Date;

  /** Horas seleccionadas (HH:mm) */
  horaInicio: string = '08:00';
  horaFin: string = '12:00';
  hoy: Date = new Date();

  /** Emitimos el rango seleccionado hacia el padre */
  @Output() rangoSeleccionado = new EventEmitter<{ inicio: Date; fin: Date }>();

  ngOnInit(): void {
    this.hoy.setHours(0, 0, 0, 0);
  }

  confirmarRango() {
    if (!this.fechaInicio || !this.fechaFin) {
      alert('⚠️ Selecciona las fechas de inicio y fin.');
      return;
    }
    const ahora = new Date();

    
    const inicio = this.combinarFechaHora(this.fechaInicio, this.horaInicio);
    const fin = this.combinarFechaHora(this.fechaFin, this.horaFin);

    if (fin <= inicio) {
      alert('⚠️ La fecha y hora de fin deben ser posteriores al inicio.');
      return;
    }
    if (inicio < ahora) {
      alert('⚠️ La fecha/hora de inicio no puede ser en el pasado.');
      return;
    }
    this.rangoSeleccionado.emit({ inicio, fin });
  }

  /** Combina la fecha seleccionada con la hora en formato HH:mm */
  private combinarFechaHora(fecha: Date, hora: string): Date {
    const [h, m] = hora.split(':').map(Number);
    const nueva = new Date(fecha);
    nueva.setHours(h, m, 0, 0);
    return nueva;
  }
}

