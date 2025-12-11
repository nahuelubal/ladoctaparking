import { Component } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-pago-pendiente',
  template: `
    <div class="pago-container">
      <h2>🕒 Pago Pendiente</h2>
      <p>Tu pago está en proceso. Se actualizará una vez confirmado.</p>
      <button mat-raised-button color="primary" (click)="volver()">Volver</button>
    </div>
  `
})
export class PagoPendienteComponent {
  constructor(private router: Router) {}
  volver() {
    this.router.navigate(['/abonos']);
  }
}
