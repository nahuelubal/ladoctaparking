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
import { TipoVehiculoService, TipoVehiculoDTO } from '../../../../core/services/tipo-vehiculo.service'; // ✅ nuevo import

@Component({
  selector: 'app-nueva-reserva',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule,
    MatCardModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule,
    CalendarioDisponibilidadComponent
  ],
  templateUrl: './nueva-reserva.html',
  styleUrls: ['./nueva-reserva.css']
})
export class NuevaReservaComponent implements OnInit {

  espacios = signal<EspacioDTO[]>([]);
  tiposVehiculo = signal<TipoVehiculoDTO[]>([]); // ✅ nuevo
  cargando = signal<boolean>(false);
  form!: FormGroup;

  constructor(
    private fb: FormBuilder,
    private api: ReservaService,
    private espaciosApi: EspacioService,
    private tipoVehiculoApi: TipoVehiculoService, // ✅ nuevo
    private tokenService: TokenserviceService
  ) {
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
    if (id) this.form.patchValue({ usuarioId: id });

    this.cargarEspaciosLibres();
    this.cargarTiposVehiculo(); // ✅ nuevo
  }

  cargarEspaciosLibres() {
    this.espaciosApi.listar('LIBRE').subscribe({
      next: list => this.espacios.set(list),
      error: err => console.error('Error cargando espacios:', err)
    });
  }

  cargarTiposVehiculo() { // ✅ nuevo
    this.tipoVehiculoApi.listar().subscribe({
      next: list => this.tiposVehiculo.set(list),
      error: err => console.error('Error cargando tipos de vehículo:', err)
    });
  }

  onRangoSeleccionado(rango: { inicio: Date; fin: Date }) {
    const inicio = rango.inicio.toISOString().slice(0, 16);
    const fin = rango.fin.toISOString().slice(0, 16);
    this.form.patchValue({ fechaInicio: inicio, fechaFin: fin });
  }

  crear() {
    if (this.form.invalid) return;

    const raw = this.form.value;
    const body = {
      ...raw,
      fechaInicio: raw.fechaInicio?.toString().replace(' ', 'T'),
      fechaFin: raw.fechaFin?.toString().replace(' ', 'T')
    };

    this.cargando.set(true);
    this.api.crear(body).subscribe({
      next: () => {
        this.cargando.set(false);
        this.form.reset();
        const id = this.tokenService.getUserId?.() ?? 0;
        if (id) this.form.patchValue({ usuarioId: id });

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
