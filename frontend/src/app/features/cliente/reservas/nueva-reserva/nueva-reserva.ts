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
import { TipoVehiculoService, TipoVehiculoDTO } from '../../../../core/services/tipo-vehiculo.service';
import { Subscription, debounceTime, distinctUntilChanged } from 'rxjs';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-nueva-reserva',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule,
    MatCardModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule,
    CalendarioDisponibilidadComponent,MatIconModule
  ],
  templateUrl: './nueva-reserva.html',
  styleUrls: ['./nueva-reserva.css']
})
export class NuevaReservaComponent implements OnInit {

  espacios = signal<EspacioDTO[]>([]);
  tiposVehiculo = signal<TipoVehiculoDTO[]>([]);
  cargando = signal<boolean>(false);
  fechaMinima = '';
  precioEstimado = signal<number>(0);
  horasEstimadas = signal<number>(0);

  private sub?: Subscription;
  form!: FormGroup;

  constructor(
    private fb: FormBuilder,
    private api: ReservaService,
    private espaciosApi: EspacioService,
    private tipoVehiculoApi: TipoVehiculoService,
    private tokenService: TokenserviceService
  ) {
    this.form = this.fb.group({
      usuarioId: [null, Validators.required],
      patente: [
        '',
        [
          Validators.required,
          Validators.pattern(/^[A-Z0-9]{6,7}$/)   // misma validación que en generar-ticket
        ]
      ],
      tipoVehiculoId: [null, Validators.required],
      espacioId: [null, Validators.required],
      fechaInicio: ['', Validators.required],
      fechaFin: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    const id = this.tokenService.getUserId?.() ?? 0;
    if (id) this.form.patchValue({ usuarioId: id });
    const ahora = new Date();
    ahora.setSeconds(0, 0);
    this.fechaMinima = ahora.toISOString().slice(0, 16);

    this.cargarEspaciosLibres();
    this.cargarTiposVehiculo();

    this.sub = this.form.valueChanges
      .pipe(debounceTime(400), distinctUntilChanged())
      .subscribe(() => this.recalcularPrecio());

    this.form.get('tipoVehiculoId')?.valueChanges.subscribe((tipoId) => {
      const disponibles = this.espaciosFiltrados;
      if (disponibles.length > 0) {
        this.form.patchValue({ espacioId: disponibles[0].id }, { emitEvent: true });
      } else {
        this.form.patchValue({ espacioId: null }, { emitEvent: true });
      }
    });
  }


  ngOnDestroy(): void {
    this.sub?.unsubscribe();
  }

  cargarEspaciosLibres() {
    this.espaciosApi.listar('LIBRE').subscribe({
      next: list => this.espacios.set(list),
      error: err => console.error('Error cargando espacios:', err)
    });
  }

  cargarTiposVehiculo() {
    this.tipoVehiculoApi.listar().subscribe({
      next: list => this.tiposVehiculo.set(list),
      error: err => console.error('Error cargando tipos de vehículo:', err)
    });
  }

  onRangoSeleccionado(rango: { inicio: Date; fin: Date }) {
    const inicioLocal = new Date(rango.inicio.getTime() - rango.inicio.getTimezoneOffset() * 60000)
      .toISOString()
      .slice(0, 16);
    const finLocal = new Date(rango.fin.getTime() - rango.fin.getTimezoneOffset() * 60000)
      .toISOString()
      .slice(0, 16);

    this.form.patchValue({ fechaInicio: inicioLocal, fechaFin: finLocal });
  }

  private recalcularPrecio() {
    const tipoVehiculoId = this.form.get('tipoVehiculoId')?.value;
    const inicio = this.form.get('fechaInicio')?.value;
    const fin = this.form.get('fechaFin')?.value;

    if (!tipoVehiculoId || !inicio || !fin) {
      this.precioEstimado.set(0);
      this.horasEstimadas.set(0);
      return;
    }

    const horas = this.calcHoras(inicio, fin);
    this.horasEstimadas.set(horas);

    if (horas <= 0) {
      this.precioEstimado.set(0);
      return;
    }

    this.api.calcularPrecio(+tipoVehiculoId, inicio, fin).subscribe({
      next: (precio) => {
        this.precioEstimado.set(precio ?? 0);
      },
      error: (err) => {
        console.error('Error al calcular precio estimado', err);
        this.precioEstimado.set(0);
      }
    });
  }

  private calcHoras(inicioStr: string, finStr: string): number {
    const i = new Date(inicioStr);
    const f = new Date(finStr);
    const diffMs = f.getTime() - i.getTime();
    if (isNaN(diffMs) || diffMs <= 0) return 0;

    const minutos = diffMs / (1000 * 60);
    const horasCompletas = Math.max(1, Math.ceil(minutos / 60));
    return horasCompletas;
  }
  get espaciosFiltrados(): EspacioDTO[] {
    const tipoId = this.form.get('tipoVehiculoId')?.value;
    const todos = this.espacios();
    if (!tipoId) return todos;
    return todos.filter(e => e.tipoVehiculoId === tipoId);
  }
  crear() {
    if (this.form.invalid) return;
    const inicio = new Date(this.form.value.fechaInicio);
    const ahora = new Date();

    if (inicio < ahora) {
      alert('La fecha de inicio de reserva no puede ser anterior a la fecha del dia de hoy.');
      return;
    }

    const fin = new Date(this.form.value.fechaFin);

    if (fin <= inicio) {
      alert('La fecha de fin debe ser posterior al inicio.');
      return;
    }

    const raw = this.form.value;
    const body = {
      ...raw,
      patente: raw.patente?.toString().toUpperCase(),          // 👈 importante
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
        this.precioEstimado.set(0);
        this.horasEstimadas.set(0);
        alert('✅ Reserva creada correctamente');
      },
      error: err => {
        this.cargando.set(false);
        console.error('Error al crear reserva', err);

        const msg =
          err.error?.message ||
          err.error?.error ||
          '❌ Ocurrió un error al crear la reserva';

        alert(msg);
      }
    });

  }
}
