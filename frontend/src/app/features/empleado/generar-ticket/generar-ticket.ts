import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatInputModule } from '@angular/material/input';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { HttpClient, HttpClientModule } from '@angular/common/http';
import { TicketDialogComponent } from '../ticket-dialog/ticket-dialog';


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
    HttpClientModule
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
    private http: HttpClient,
    private dialog: MatDialog
  ) {}

  ngOnInit() {
    this.form = this.fb.group({
      patente: ['', [Validators.required, Validators.pattern(/^[A-Z0-9]{6,7}$/)]],
      tipoVehiculo: ['', Validators.required]
    });

    this.http.get<any[]>('http://localhost:8080/api/tickets/tipos-vehiculos').subscribe({
      next: (data) => (this.tiposVehiculo = data),
      error: (err) => console.error('Error al cargar tipos de vehículo', err)
    });
  }

  registrarEntrada() {
    if (this.form.invalid) return;

    this.cargando = true;
    this.http.post<any>('http://localhost:8080/api/tickets/entrada', this.form.value).subscribe({
      next: (ticket) => {
        this.cargando = false;
        this.dialog.open(TicketDialogComponent, {
          width: '420px',
          data: ticket
        });
        this.form.reset();
      },
      error: (err) => {
        this.cargando = false;
        console.error('Error al registrar entrada', err);
      }
    });
  }
}
