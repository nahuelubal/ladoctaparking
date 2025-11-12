import { Component, OnInit, ViewChild, AfterViewInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatPaginator, MatPaginatorModule } from '@angular/material/paginator';
import { UserService } from '../../../core/services/user.service';
import { DialogEmpleadoComponent } from './dialog-empleado/dialog-empleado';

@Component({
  selector: 'app-empleados',
  standalone: true,
  imports: [
    CommonModule,
    MatTableModule,
    MatIconModule,
    MatButtonModule,
    MatDialogModule,
    MatSnackBarModule,
    MatPaginatorModule
  ],
  templateUrl: './empleados.html',
  styleUrls: ['./empleados.css']
})
export class EmpleadosComponent implements OnInit, AfterViewInit {
  displayedColumns: string[] = ['nombre', 'email', 'acciones'];
  dataSource = new MatTableDataSource<any>([]);
  @ViewChild(MatPaginator) paginator!: MatPaginator;

  constructor(
    private empleadoService: UserService,
    private snack: MatSnackBar,
    private dialog: MatDialog
  ) {}

  ngOnInit(): void {
    this.cargarEmpleados();
  }

  ngAfterViewInit(): void {
    this.dataSource.paginator = this.paginator;
  }

  cargarEmpleados() {
    this.empleadoService.getEmpleadosActivos().subscribe({
      next: (data) => {
        this.dataSource.data = data;
        if (this.paginator) this.dataSource.paginator = this.paginator;
      },
      error: () => this.snack.open('❌ Error al cargar empleados', 'Cerrar', { duration: 2500 })
    });
  }

  abrirDialogo(empleado?: any) {
    const dialogRef = this.dialog.open(DialogEmpleadoComponent, {
      width: '420px',
      data: empleado || null
    });
    dialogRef.afterClosed().subscribe((recargar) => recargar && this.cargarEmpleados());
  }

  eliminarEmpleado(id: number) {
    if (!confirm('¿Seguro que querés dar de baja este empleado?')) return;
    this.empleadoService.bajaEmpleado(id).subscribe({
      next: () => {
        this.snack.open('✅ Empleado dado de baja', 'Cerrar', { duration: 2500 });
        this.cargarEmpleados();
      },
      error: () => this.snack.open('❌ Error al dar de baja', 'Cerrar', { duration: 2500 })
    });
  }
}
