import { Component, EventEmitter, Input, Output, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';

import { ReservaService } from '../../../../core/services/reserva.service';
import { ReservaDTO } from '../../../../core/models/reserva.model';

@Component({
  selector: 'app-modificar-reserva',
  standalone: true,
  templateUrl: './modificar-reserva.component.html',
  styleUrls: ['./modificar-reserva.component.css'],
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
  ],
})
export class ModificarReservaComponent implements OnInit {

  @Input() reserva!: ReservaDTO;
  @Output() volver = new EventEmitter<void>();

  form!: FormGroup;
  loading = false;

  tiposVehiculo = [
    { id: 1, nombre: 'Auto' },
    { id: 2, nombre: 'Moto' },
    { id: 3, nombre: 'Camioneta' },
  ];

  constructor(
    private fb: FormBuilder,
    private reservaService: ReservaService
  ) {}

  ngOnInit(): void {
    this.form = this.fb.group({
      espacioId: [this.reserva.espacioId, Validators.required],
      tipoVehiculoId: [this.reserva.tipoVehiculoId, Validators.required],
      patente: [this.reserva.patente, Validators.required],
      fechaInicio: [this.reserva.fechaInicio, Validators.required],
      fechaFin: [this.reserva.fechaFin, Validators.required],
    }, {
      validators: this.validarFechas.bind(this)
    });
  }

  // 🔎 Valida fecha de inicio >= ahora y fin > inicio
  private validarFechas(form: FormGroup) {
    const inicioRaw = form.get('fechaInicio')?.value;
    const finRaw = form.get('fechaFin')?.value;

    if (!inicioRaw || !finRaw) return null;

    const inicio = new Date(inicioRaw);
    const fin = new Date(finRaw);
    const ahora = new Date();

    if (inicio < ahora) return { inicioPasado: true };
    if (fin <= inicio) return { finInvalida: true };

    return null;
  }

  // 🔥 Normaliza ISO para Java (sin Z, sin timezone)
  private limpiarISO(dateString: string): string {
    const d = new Date(dateString);

    const year = d.getFullYear();
    const month = (d.getMonth() + 1).toString().padStart(2, '0');
    const day = d.getDate().toString().padStart(2, '0');
    const hours = d.getHours().toString().padStart(2, '0');
    const minutes = d.getMinutes().toString().padStart(2, '0');

    // Java espera "yyyy-MM-ddTHH:mm"
    return `${year}-${month}-${day}T${hours}:${minutes}`;
  }

  guardar() {
    if (this.form.invalid) {
      alert('⚠ Revisá las fechas, hay errores.');
      return;
    }

    const raw = this.form.value;

    // Convertimos FECHAS a formato que Java puede parsear
    const inicioIso = this.limpiarISO(raw.fechaInicio);
    const finIso = this.limpiarISO(raw.fechaFin);

    const body = {
      ...raw,
      fechaInicio: inicioIso,
      fechaFin: finIso,
      usuarioId: this.reserva.usuarioId
    };

    this.loading = true;

    // 1️⃣ Verificar disponibilidad excluyendo esta misma reserva
    this.reservaService.verificarDisponibilidad(
      this.reserva.id,
      body.espacioId,
      body.fechaInicio,
      body.fechaFin
    ).subscribe({
      next: (disponible) => {
        if (!disponible) {
          this.loading = false;
          alert('❌ Ese espacio ya está reservado en ese horario.');
          return;
        }

        // 2️⃣ Enviar modificación real
        this.reservaService.modificar(this.reserva.id, body)
          .subscribe({
            next: () => {
              this.loading = false;
              alert('Reserva modificada con éxito');
              this.volver.emit();
            },
            error: (err) => {
              this.loading = false;
              alert(err.error?.message || 'Error al modificar');
            }
          });
      },

      error: () => {
        this.loading = false;
        alert('Error al confirmar disponibilidad');
      }
    });
  }
}
