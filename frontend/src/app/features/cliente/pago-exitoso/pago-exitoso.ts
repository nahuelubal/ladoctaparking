import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { PagoService } from '../../../core/services/pago.service';


@Component({
  selector: 'app-pago-exitoso',
  template: `
    <div class="pago-container">
      <h2>✅ Pago Exitoso</h2>
      <p>Confirmando tu abono...</p>
    </div>
  `
})
export class PagoExitosoComponent implements OnInit {
  constructor(private pagoService: PagoService, private router: Router) {}

  ngOnInit() {
    const abonoId = localStorage.getItem('abonoEnPago');
    if (abonoId) {
      this.pagoService.confirmarPago(+abonoId).subscribe({
        next: () => {
          alert('Abono confirmado correctamente ✅');
          localStorage.removeItem('abonoEnPago');
          this.router.navigate(['/abonos']);
        },
        error: (err) => {
          console.error('Error al confirmar pago', err);
          alert('Error al confirmar el pago.');
        }
      });
    }
  }
}
