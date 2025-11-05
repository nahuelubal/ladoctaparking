import { Component, EventEmitter, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { FormsModule } from '@angular/forms';
import { provideNativeDateAdapter } from '@angular/material/core';

@Component({
  selector: 'app-calendario-disponibilidad',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatDatepickerModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule
  ],
  providers: [provideNativeDateAdapter()],
  templateUrl: './calendario-disponibilidad.html',
  styleUrl: './calendario-disponibilidad.css'
})
export class CalendarioDisponibilidadComponent implements OnInit {

  /** Fecha de inicio y fin seleccionadas */
  fechaInicio?: Date;
  fechaFin?: Date;

  /** Emitimos el rango seleccionado hacia el padre */
  @Output() rangoSeleccionado = new EventEmitter<{inicio: Date, fin: Date}>();

  ngOnInit(): void {}

  confirmarRango() {
    if (this.fechaInicio && this.fechaFin && this.fechaFin > this.fechaInicio) {
      this.rangoSeleccionado.emit({
        inicio: this.fechaInicio,
        fin: this.fechaFin
      });
    } else {
      alert('⚠️ Selecciona un rango válido (la fecha fin debe ser posterior)');
    }
  }
}
