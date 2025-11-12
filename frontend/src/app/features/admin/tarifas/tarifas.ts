import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { TarifaService } from '../../../core/services/tarifa.service';

interface TipoVehiculo {
  id: number;
  nombre: string;
}

interface Tarifa {
  id: number;
  tipoVehiculo: TipoVehiculo;
  montoPorHora: number;
  montoPorDia: number;
  montoMensual: number;
  activo: boolean;
}

@Component({
  selector: 'app-tarifas',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatCardModule,
    MatFormFieldModule,
    MatSelectModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
    MatSnackBarModule,
    MatDialogModule
  ],
  templateUrl: './tarifas.html',
  styleUrls: ['./tarifas.css']
})
export class TarifasComponent implements OnInit {
  tarifas: Tarifa[] = [];
  tiposVehiculo: TipoVehiculo[] = [];
  selectedTarifa?: Tarifa;
  tarifaForm!: FormGroup;
  loading = false;
  cambiosDetectados = false;

  constructor(
    private fb: FormBuilder,
    private tarifaService: TarifaService,
    private snack: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.tarifaForm = this.fb.group({
      tipoVehiculo: [null, Validators.required],
      montoPorHora: [0, [Validators.required, Validators.min(0)]],
      montoPorDia: [0, [Validators.min(0)]],
      montoMensual: [0, [Validators.min(0)]]
    });

    this.cargarDatosIniciales();

    this.tarifaForm.valueChanges.subscribe(() => {
      this.detectarCambios();
    });
  }

  cargarDatosIniciales() {
    this.tarifaService.getTiposVehiculo().subscribe({
      next: (tipos) => {
        this.tiposVehiculo = tipos;
        const auto = tipos.find(t => t.nombre.toLowerCase() === 'auto');
        if (auto) {
          this.tarifaForm.get('tipoVehiculo')?.setValue(auto.id);
          this.onSeleccionarTipo(auto.id);
        }
      },
      error: () => this.snack.open('❌ Error al cargar tipos de vehículo', 'Cerrar', { duration: 2500 })
    });

    this.tarifaService.getTarifas().subscribe({
      next: (data) => (this.tarifas = data),
      error: () => this.snack.open('❌ Error al cargar tarifas', 'Cerrar', { duration: 2500 })
    });
  }

  onSeleccionarTipo(tipoId: number) {
    this.selectedTarifa = this.tarifas.find(t => t.tipoVehiculo.id === tipoId);
    if (this.selectedTarifa) {
      this.tarifaForm.patchValue({
        tipoVehiculo: this.selectedTarifa.tipoVehiculo.id,
        montoPorHora: this.selectedTarifa.montoPorHora,
        montoPorDia: this.selectedTarifa.montoPorDia,
        montoMensual: this.selectedTarifa.montoMensual
      });
      this.cambiosDetectados = false;
    }
  }

  detectarCambios() {
    if (!this.selectedTarifa) return;
    const formValue = this.tarifaForm.value;
    this.cambiosDetectados =
      formValue.montoPorHora != this.selectedTarifa.montoPorHora ||
      formValue.montoPorDia != this.selectedTarifa.montoPorDia ||
      formValue.montoMensual != this.selectedTarifa.montoMensual;
  }

  /** 🔹 Guardar cambios */
  guardarCambios() {
    if (!this.selectedTarifa || !this.cambiosDetectados) return;

    if (!confirm('¿Seguro que querés guardar los nuevos valores de la tarifa?')) return;

    const formValue = this.tarifaForm.value;
    const payload = {
      montoPorHora: formValue.montoPorHora,
      montoPorDia: formValue.montoPorDia,
      montoMensual: formValue.montoMensual
    };

    this.loading = true;

    this.tarifaService.actualizarMonto(this.selectedTarifa.id, payload).subscribe({
      next: () => {
        this.snack.open('✅ Tarifa actualizada correctamente.', 'Cerrar', { duration: 2500 });
        this.loading = false;
        this.cargarDatosIniciales();
      },
      error: () => {
        this.snack.open('❌ Error al actualizar la tarifa.', 'Cerrar', { duration: 2500 });
        this.loading = false;
      }
    });
  }
  intentarGuardar() {
    if (!this.cambiosDetectados) {
      this.snack.open('⚠️ Modificá alguna tarifa para poder guardar.', 'Cerrar', { duration: 2500 });
      return;
    }
    this.guardarCambios();
  }
}
