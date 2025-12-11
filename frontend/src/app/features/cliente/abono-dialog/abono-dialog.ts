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
  metodoPago = 'MERCADO_PAGO';

  hoy: string = new Date().toISOString().split('T')[0];

  constructor(
    private abonoService: AbonoService,
    private tarifaService: TarifaService,
    private dialogRef: MatDialogRef<AbonoDialogComponent>
  ) {}

  ngOnInit(): void {
    this.cargarTarifas();
  }

  cargarTarifas(): void {
    this.tarifaService.getTarifas().subscribe({
      next: (data) => {
        this.tarifas = data;
      },
      error: (err) => console.error('Error al cargar tarifas', err)
    });
  }

  contratarAbono(): void {
    if (!this.tipoSeleccionado || !this.patente || !this.fechaInicio) {
      alert('Completa todos los campos.');
      return;
    }

    const hoy = new Date().toISOString().split('T')[0];
    if (this.fechaInicio < hoy) {
      alert('La fecha de inicio no puede ser anterior al día de hoy.');
      return;
    }

    // ⭐ NUEVO BODY SIN usuarioId – EL BACK YA LO TOMA DEL TOKEN
    const req = {
      tipoVehiculoId: this.tipoSeleccionado.tipoVehiculo.id,
      tarifaId: this.tipoSeleccionado.id,
      patente: this.patente,
      fechaInicio: this.fechaInicio
    };

    console.log('📤 Enviando request de abono:', req);

    this.abonoService.crear(req).subscribe({
      next: (res) => {
        console.log('✅ Abono creado', res);
        this.dialogRef.close(true);
      },
      error: (err) => {
        console.error('❌ Error al crear abono', err);
        alert(err.error?.message || 'Error al crear abono');
      }
    });
  }

  cancelar(): void {
    this.dialogRef.close();
  }
}
