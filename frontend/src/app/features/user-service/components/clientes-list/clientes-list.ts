import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ClienteService } from '../services/cliente.service';
import { Cliente } from '../models/cliente.model';

@Component({
  selector: 'app-clientes-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './clientes-list.html',
  styleUrls: ['./clientes-list.css']
})
export class ClientesListComponent implements OnInit {

  clientes: Cliente[] = [];
  editingCliente: Cliente | null = null;

  constructor(private clienteService: ClienteService) { }

  ngOnInit(): void {
    this.cargarClientes();
  }

  cargarClientes(): void {
    this.clienteService.getClientes().subscribe({
      next: (data) => this.clientes = data,
      error: (err) => console.error('Error al cargar clientes', err)
    });
  }

  editar(cliente: Cliente): void {
    this.editingCliente = { ...cliente };
  }

  guardar(): void {
    if (!this.editingCliente) return;

    this.clienteService.editarCliente(this.editingCliente.id!, this.editingCliente)
      .subscribe({
        next: () => {
          this.cargarClientes();
          this.editingCliente = null;
        },
        error: (err) => console.error('Error al guardar cliente', err)
      });
  }

  cancelar(): void {
    this.editingCliente = null;
  }

  baja(cliente: Cliente): void {
    if (!confirm(`¿Desea dar de baja a ${cliente.nombre}?`)) return;

    this.clienteService.bajaCliente(cliente.id!).subscribe({
      next: () => this.cargarClientes(),
      error: (err) => console.error('Error al dar baja', err)
    });
  }
}
