import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogRef } from '@angular/material/dialog';
import { AbonoService } from '../../../core/services/abono.service';
import { TarifaService } from '../../../core/services/tarifa.service';

@Component({
  selector: 'app-abono-dialog',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatFormFieldModule,
    MatSelectModule,
    MatInputModule,
    MatButtonModule
  ],
  templateUrl: './abono-dialog.html',
  styleUrls: ['./abono-dialog.css']
})
export class AbonoDialogComponent implements OnInit {

  tarifas: any[] = [];
  tipoSeleccionado: any = null;
  patente: string = '';
  fechaInicio: string = '';
  usuarioId = Number(localStorage.getItem('userId')) || 5; // ⚙️ ajustar según tu login
  espacioId = 1; // ⚙️ por ahora fijo, luego podés seleccionar un espacio libre
  metodoPago = 'EFECTIVO'; // o 'MERCADO_PAGO'

  constructor(
    private abonoService: AbonoService,
    private tarifaService: TarifaService,
    private dialogRef: MatDialogRef<AbonoDialogComponent>
  ) {}

  ngOnInit(): void {
    this.cargarTarifas();
  }

  /** 🔹 Cargar tarifas activas desde el backend */
  cargarTarifas(): void {
    this.tarifaService.getTarifas().subscribe({
      next: (data) => {
        this.tarifas = data;
      },
      error: (err) => console.error('Error al cargar tarifas', err)
    });
  }

  /** 🔹 Crear abono mensual */
  contratarAbono(): void {
    if (!this.tipoSeleccionado || !this.patente || !this.fechaInicio) {
      alert('Completa todos los campos.');
      return;
    }

    const req = {
      usuarioId: this.usuarioId,
      espacioId: this.espacioId,
      tipoVehiculoId: this.tipoSeleccionado.tipoVehiculo.id,
      tarifaId: this.tipoSeleccionado.id,
      metodoPago: this.metodoPago
    };

    console.log('📤 Enviando request:', req);

    this.abonoService.crear(req).subscribe({
      next: (res) => {
        console.log('✅ Abono creado', res);
        this.dialogRef.close(true);
      },
      error: (err) => {
        console.error('❌ Error al crear abono', err);
        alert('Error al crear abono');
      }
    });
  }

  cancelar(): void {
    this.dialogRef.close();
  }
}
