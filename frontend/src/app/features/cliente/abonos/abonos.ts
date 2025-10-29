import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDialog } from '@angular/material/dialog';
import { AbonoService } from '../../../core/services/abono.service';
import { AbonoDialogComponent } from '../abono-dialog/abono-dialog';

/** 🔹 Modelo que refleja la estructura real del backend */
export interface Abono {
  id: number;
  usuarioId: number;
  espacio: { id: number; codigo: string };
  tipoVehiculo: { id: number; nombre: string };
  tarifa: { id: number; montoMensual: number };
  fechaInicio: string;
  fechaFin: string;
  estado: 'ACTIVO' | 'CANCELADO' | 'VENCIDO';
}

@Component({
  selector: 'app-abono-list',
  standalone: true,
  imports: [CommonModule, MatButtonModule, MatIconModule],
  templateUrl: './abonos.html',
  styleUrls: ['./abonos.css']
})
export class AbonosComponent implements OnInit {
  abonos: Abono[] = [];

  constructor(
    private abonoService: AbonoService,
    private dialog: MatDialog
  ) {}

  ngOnInit() {
    this.cargarAbonos();
  }

  /** 🔹 Obtiene todos los abonos del backend */
  cargarAbonos() {
    this.abonoService.getAll().subscribe({
      next: (data) => {
        this.abonos = data;
      },
      error: (err) => console.error('Error al cargar abonos', err)
    });
  }

  /** 🔹 Abre el diálogo de creación */
  abrirDialogoNuevoAbono() {
    const dialogRef = this.dialog.open(AbonoDialogComponent, { width: '500px' });
    dialogRef.afterClosed().subscribe((resultado) => {
      if (resultado) this.cargarAbonos();
    });
  }

  /** 🔹 Renovar un abono existente */
  renovar(abono: Abono) {
    this.abonoService.renovar(abono.id).subscribe({
      next: () => this.cargarAbonos(),
      error: (err) => console.error('Error al renovar abono', err)
    });
  }

  /** 🔹 Cancelar un abono activo */
  cancelar(abono: Abono) {
    if (confirm(`¿Seguro deseas cancelar el abono del espacio ${abono.espacio.codigo}?`)) {
      this.abonoService.cancelar(abono.id).subscribe({
        next: () => this.cargarAbonos(),
        error: (err) => console.error('Error al cancelar abono', err)
      });
    }
  }
}
