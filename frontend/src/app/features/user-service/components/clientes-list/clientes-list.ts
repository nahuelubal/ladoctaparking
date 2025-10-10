import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';

interface Cliente {
  id: number;
  nombre: string;
  email: string;
  telefono: string;
}

@Component({
  selector: 'app-clientes-list',
  standalone: true,
  imports: [CommonModule, MatTableModule, MatIconModule, MatButtonModule],
  templateUrl: './clientes-list.html',
  styleUrls: ['./clientes-list.css']
})
export class ClientesListComponent {
  columnas: string[] = ['id', 'nombre', 'email', 'telefono', 'acciones'];
  clientes: Cliente[] = [
    { id: 1, nombre: 'Juan Pérez', email: 'juan@mail.com', telefono: '123456789' },
    { id: 2, nombre: 'María Gómez', email: 'maria@mail.com', telefono: '987654321' },
  ];

  editar(cliente: Cliente) {
    console.log('Editar cliente', cliente);
  }

  eliminar(cliente: Cliente) {
    console.log('Eliminar cliente', cliente);
    // aquí podés implementar la baja lógica
  }
}
