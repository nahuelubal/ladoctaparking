import { Component, OnInit, ViewChild, AfterViewInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatPaginator, MatPaginatorModule } from '@angular/material/paginator';
import { UserService } from '../../../core/services/user.service';

@Component({
  selector: 'app-clientes',
  standalone: true,
  imports: [
    CommonModule,
    MatTableModule,
    MatIconModule,
    MatButtonModule,
    MatSnackBarModule,
    MatPaginatorModule
  ],
  templateUrl: './clientes.html',
  styleUrls: ['./clientes.css']
})
export class ClientesComponent implements OnInit, AfterViewInit {
  displayedColumns: string[] = ['nombre', 'email', 'acciones'];
  dataSource = new MatTableDataSource<any>([]);
  @ViewChild(MatPaginator) paginator!: MatPaginator;

  constructor(
    private userService: UserService,
    private snack: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.cargarClientes();
  }

  ngAfterViewInit(): void {
    this.dataSource.paginator = this.paginator;
  }

  cargarClientes(): void {
    this.userService.getClientesActivos().subscribe({
      next: (data) => {
        this.dataSource.data = data;
        if (this.paginator) this.dataSource.paginator = this.paginator;
      },
      error: () => this.snack.open('❌ Error al cargar clientes', 'Cerrar', { duration: 2500 })
    });
  }

  eliminarCliente(id: number): void {
    if (!confirm('¿Seguro que querés dar de baja este cliente?')) return;
    this.userService.bajaCliente(id).subscribe({
      next: () => {
        this.snack.open('✅ Cliente dado de baja', 'Cerrar', { duration: 2500 });
        this.cargarClientes();
      },
      error: () => this.snack.open('❌ Error al dar de baja', 'Cerrar', { duration: 2500 })
    });
  }
}
