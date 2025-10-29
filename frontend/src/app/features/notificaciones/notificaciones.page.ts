import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatTableModule } from '@angular/material/table';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatSelectModule } from '@angular/material/select';
import { MatIconModule } from '@angular/material/icon';
import { MatTooltipModule } from '@angular/material/tooltip';
import { FormsModule } from '@angular/forms';
import {
  NotificacionService,
  Notificacion,
  NotificacionCreate,
} from '../../core/services/notificacion.service';

@Component({
  selector: 'app-notificaciones',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    FormsModule,
    MatCardModule,
    MatTableModule,
    MatInputModule,
    MatButtonModule,
    MatSelectModule,
    MatIconModule,
    MatTooltipModule,
  ],
  templateUrl: './notificaciones.page.html',
  styleUrls: ['./notificaciones.page.css'],
})
export class NotificacionesPage implements OnInit {
  cols = ['creadoEn', 'destinatario', 'asunto', 'tipo', 'estado'];
  items = signal<Notificacion[]>([]);
  loading = signal(false);
  filtros: any = { destinatario: '', tipo: '', estado: '' };

  // ✅ Declaración segura del FormGroup
  form!: FormGroup;

  constructor(private fb: FormBuilder, private api: NotificacionService) {}

  ngOnInit(): void {
    // ✅ Inicialización dentro de ngOnInit (evita TS2729)
    this.form = this.fb.group({
      destinatario: ['', [Validators.required, Validators.email]],
      asunto: ['', Validators.required],
      cuerpo: ['', Validators.required],
      tipo: ['GENERICA'],
    });

    this.cargar();
  }

  cargar() {
    this.loading.set(true);
    this.api
      .listar({ ...this.filtros, page: 0, size: 50 }) // 👈 asegurate de page = 0
      .subscribe({
        next: (res) => {
          console.log('📬 Respuesta notificaciones:', res);
          if (Array.isArray(res.content)) {
            this.items.set(res.content);
          } else if (Array.isArray(res)) {
            this.items.set(res);
          } else {
            console.warn('⚠ Formato inesperado:', res);
            this.items.set([]);
          }
          this.loading.set(false);
        },
        error: (err) => {
          console.error('❌ Error cargando notificaciones:', err);
          this.loading.set(false);
          this.items.set([]);
        },
      });
  }



  enviar() {
    if (this.form.invalid) return;
    const body: NotificacionCreate = {
      ...this.form.value,
      enviarAhora: true,
    } as any;
    this.loading.set(true);
    this.api.crear(body).subscribe({
      next: () => {
        this.form.reset({ tipo: 'GENERICA' });
        this.cargar();
      },
      complete: () => this.loading.set(false),
    });
  }

  guardar() {
    if (this.form.invalid) return;
    const body: NotificacionCreate = {
      ...this.form.value,
      enviarAhora: false,
    } as any;
    this.api.crear(body).subscribe(() => this.cargar());
  }

  reenviar(id: number) {
    this.api.reenviar(id).subscribe(() => this.cargar());
  }
}
