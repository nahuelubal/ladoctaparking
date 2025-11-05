import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators, FormGroup } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { ReservaService } from '../../../../core/services/reserva.service';
import { EspacioService, EspacioDTO } from '../../../../core/services/espacio.service';
import { CalendarioDisponibilidadComponent } from '../calendario/calendario-disponibilidad';
import { TokenserviceService } from '../../../../core/services/tokenservice.service';

@Component({
  selector: 'app-nueva-reserva',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule,
    MatCardModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule,
    CalendarioDisponibilidadComponent
  ],
  templateUrl: './nueva-reserva.html',
  styleUrls: ['./nueva-reserva.css'] // 👈 array, no "styleUrl"
})
export class NuevaReservaComponent implements OnInit {
  espacios = signal<EspacioDTO[]>([]);
  cargando = signal<boolean>(false);

  // 👇 declaramos y luego inicializamos en el constructor (o en ngOnInit)
  form!: FormGroup;

  constructor(
    private fb: FormBuilder,
    private api: ReservaService,
    private espaciosApi: EspacioService,
    private tokenService: TokenserviceService
  ) {
    // ✅ inicialización aquí evita "Property 'fb' is used before its initialization"
    this.form = this.fb.group({
      usuarioId: [null, Validators.required],
      tipoVehiculoId: [null, Validators.required],
      espacioId: [null, Validators.required],
      fechaInicio: ['', Validators.required],
      fechaFin: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    const id = this.tokenService.getUserId?.() ?? 0;
    if (id) this.form.get('usuarioId')?.setValue(id); // evita problemas de tipos

    this.cargarEspaciosLibres();
  }

  cargarEspaciosLibres() {
    this.espaciosApi.listar('LIBRE').subscribe({
      next: list => this.espacios.set(list),
      error: err => console.error('Error cargando espacios:', err)
    });
  }

  onRangoSeleccionado(rango: { inicio: Date; fin: Date }) {
    const inicio = rango.inicio.toISOString().slice(0, 16).replace('T', ' ');
    const fin = rango.fin.toISOString().slice(0, 16).replace('T', ' ');
    this.form.patchValue({ fechaInicio: inicio, fechaFin: fin } as any);
  }

  crear() {
    if (this.form.invalid) return;
    this.cargando.set(true);
    this.api.crear(this.form.value as any).subscribe({
      next: () => {
        this.cargando.set(false);
        this.form.reset();
        this.cargarEspaciosLibres();
        alert('✅ Reserva creada correctamente');
      },
      error: err => {
        this.cargando.set(false);
        console.error('Error al crear reserva', err);
        alert('❌ Ocurrió un error al crear la reserva');
      }
    });
  }
}
