import { Component, OnInit, AfterViewInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatInputModule } from '@angular/material/input';
import { MatNativeDateModule } from '@angular/material/core';
import { Chart, registerables } from 'chart.js';
import { ReportesService } from '../core/services/reportes.service';

Chart.register(...registerables);

@Component({
  selector: 'app-reportes',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatCardModule,
    MatButtonModule,
    MatFormFieldModule,
    MatDatepickerModule,
    MatInputModule,
    MatNativeDateModule
  ],
  templateUrl: './reportes.component.html',
  styleUrls: ['./reportes.component.css'],
  providers: [DatePipe]
})
export class ReportesComponent implements OnInit, AfterViewInit {
  fromDate: Date = new Date(new Date().setDate(new Date().getDate() - 7));
  toDate: Date = new Date();

  ocupacion: any;
  ingresos: any;
  abonosVencidos: any;

  private ocupacionChart?: Chart;
  private franjaChart?: Chart;

  constructor(private api: ReportesService, private dp: DatePipe) {}

  ngOnInit(): void {
    this.cargarDatos();
  }

  ngAfterViewInit(): void {
    this.initCharts();
  }

  private initCharts(): void {
    const ocupacionCtx = document.getElementById('ocupacionChart') as HTMLCanvasElement;
    const franjaCtx = document.getElementById('franjaChart') as HTMLCanvasElement;

    this.ocupacionChart = new Chart(ocupacionCtx, {
      type: 'line',
      data: {
        labels: [],
        datasets: [{
          label: 'Ocupación (%)',
          data: [],
          borderColor: '#1976d2',
          backgroundColor: 'rgba(25,118,210,0.2)',
          fill: true,
          tension: 0.3
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        scales: { y: { beginAtZero: true, max: 100 } }
      }
    });

    this.franjaChart = new Chart(franjaCtx, {
      type: 'bar',
      data: {
        labels: [],
        datasets: [{
          label: 'Ocupación promedio (%)',
          data: [],
          backgroundColor: '#0077cc'
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        scales: { y: { beginAtZero: true, max: 100 } }
      }
    });
  }

  cargarDatos(): void {
    const fromIso = this.dp.transform(this.fromDate, "yyyy-MM-dd'T'00:00:00")!;
    const toIso = this.dp.transform(this.toDate, "yyyy-MM-dd'T'23:59:59")!;

    this.api.getOcupacion(fromIso, toIso).subscribe(res => {
      this.ocupacion = res;
      if (this.ocupacionChart) {
        this.ocupacionChart.data.labels = res.ocupacionDiaria.map((d: any) => d.fecha);
        this.ocupacionChart.data.datasets[0].data = res.ocupacionDiaria.map((d: any) => d.porcentaje);
        this.ocupacionChart.update();
      }
    });

    this.api.getIngresos(fromIso, toIso).subscribe(res => this.ingresos = res);
    this.api.getAbonosVencidos().subscribe(res => this.abonosVencidos = res);

    this.api.getOcupacionPorFranja(fromIso, toIso, 'HOUR').subscribe((res: any[]) => {
      if (this.franjaChart) {
        this.franjaChart.data.labels = res.map(f => {
          const d = this.dp.transform(f.desde, 'HH:mm');
          const h = this.dp.transform(f.hasta, 'HH:mm');
          return `${d} - ${h}`;
        });
        this.franjaChart.data.datasets[0].data = res.map(f => f.ocupacionPromedio);
        this.franjaChart.update();
      }
    });
  }
}
