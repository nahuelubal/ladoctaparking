import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatInputModule } from '@angular/material/input';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { HttpClientModule, HttpErrorResponse } from '@angular/common/http';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';   // 👈 NUEVO
import { TicketDialogComponent } from '../ticket-dialog/ticket-dialog';
import { TicketService } from '../../../core/services/ticket.service';


@Component({
  selector: 'app-ticket-entrada',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatSelectModule,
    MatButtonModule,
    MatInputModule,
    MatDialogModule,
    HttpClientModule,
    MatSnackBarModule       
  ],
  templateUrl: './generar-ticket.html',
  styleUrls: ['./generar-ticket.css']
})
export class GenerarTicketComponent implements OnInit {
  form!: FormGroup;
  tiposVehiculo: any[] = [];
  cargando = false;

  constructor(
    private fb: FormBuilder,
    private dialog: MatDialog,
    private ticketService: TicketService,
    private snackBar: MatSnackBar      
  ) {}

  ngOnInit() {
    this.form = this.fb.group({
      patente: ['', [Validators.required, Validators.pattern(/^[A-Z0-9]{6,7}$/)]],
      tipoVehiculo: ['', Validators.required]
    });

    this.ticketService.getTiposVehiculos().subscribe({
      next: (data) => (this.tiposVehiculo = data),
      error: (err) => console.error('Error al cargar tipos de vehículo', err)
    });
  }

  registrarEntrada() {
    if (this.form.invalid) return;

    this.cargando = true;

    const data = {
      patente: this.form.value.patente.toUpperCase(),
      tipoVehiculoId: this.form.value.tipoVehiculo
    };

    this.ticketService.registrarEntrada(data).subscribe({
      next: (ticket) => {
        this.cargando = false;
        this.dialog.open(TicketDialogComponent, {
          width: '420px',
          data: ticket
        });
        this.form.reset();
      },
      error: (err: HttpErrorResponse) => {
        this.cargando = false;
        console.error('Error al registrar entrada', err);

        const mensaje =
          err.error?.message ||
          err.error ||
          'Error al registrar la entrada del vehículo.';

        if (mensaje.toLowerCase().includes('patente')) {
          this.form.get('patente')?.setErrors({ duplicada: true });
        }

        this.snackBar.open(mensaje, 'Cerrar', {
          duration: 4000,
          horizontalPosition: 'center',
          verticalPosition: 'top'
        });
      }
    });
  }
}
