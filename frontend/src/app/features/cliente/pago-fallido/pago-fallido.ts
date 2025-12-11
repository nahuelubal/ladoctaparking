import { Component } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-pago-fallido',
  template: `
    <div class="pago-container">
      <h2>❌ Pago Fallido</h2>
      <p>Tu pago no pudo ser procesado. Inténtalo nuevamente.</p>
      <button mat-raised-button color="primary" (click)="volver()">Volver</button>
    </div>
  `
})
export class PagoFallidoComponent {
  constructor(private router: Router) {}
  volver() {
    this.router.navigate(['/abonos']);
  }
}
