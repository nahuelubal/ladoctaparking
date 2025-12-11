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
  NotificacionCreate
} from '../../core/services/notificacion.service';
import { UserService } from '../../core/services/user.service';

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
    MatTooltipModule
  ],
  templateUrl: './notificaciones.page.html',
  styleUrls: ['./notificaciones.page.css']
})
export class NotificacionesPage implements OnInit {

  cols = ['creadoEn', 'destinatario', 'asunto', 'tipo', 'estado'];
  items = signal<Notificacion[]>([]);
  loading = signal(false);

  filtros: any = { destinatario: '', tipo: '', estado: '' };

  form!: FormGroup;
  usuarioId!: number; // ← Ahora viene del token real

  constructor(
    private fb: FormBuilder,
    private api: NotificacionService,
    private userService: UserService
  ) {}

  ngOnInit(): void {
    // 🟦 OBTENER USUARIO REAL DEL TOKEN
    const datos = this.userService.getUserDataFromToken();

    if (!datos || !datos.idUsuario) {
      console.error("❌ No se encontró idUsuario en el token");
    } else {
      this.usuarioId = datos.idUsuario;
    }

    this.form = this.fb.group({
      destinatario: ['', [Validators.required, Validators.email]],
      asunto: ['', Validators.required],
      cuerpo: ['', Validators.required],
      tipo: ['GENERICA']
    });

    this.cargar();
  }

  cargar() {
    this.loading.set(true);
    this.api.listar({ ...this.filtros, page: 0, size: 50 }).subscribe({
      next: (res) => {
        if (Array.isArray(res?.content)) this.items.set(res.content);
        else if (Array.isArray(res)) this.items.set(res);
        else this.items.set([]);
        this.loading.set(false);
      },
      error: () => {
        this.items.set([]);
        this.loading.set(false);
      }
    });
  }

  enviar() {
    if (this.form.invalid) return;

    const body: NotificacionCreate = {
      ...this.form.value,
      enviarAhora: true,
      usuarioId: this.usuarioId  // ← Correcto
    };

    this.loading.set(true);

    this.api.crear(body).subscribe({
      next: () => {
        this.form.reset({ tipo: 'GENERICA' });
        this.cargar();
      },
      complete: () => this.loading.set(false)
    });
  }

  guardar() {
    if (this.form.invalid) return;

    const body: NotificacionCreate = {
      ...this.form.value,
      enviarAhora: false,
      usuarioId: this.usuarioId  // ← Correcto
    };

    this.api.crear(body).subscribe(() => this.cargar());
  }

  reenviar(id: number) {
    this.api.reenviar(id).subscribe(() => this.cargar());
  }
}
