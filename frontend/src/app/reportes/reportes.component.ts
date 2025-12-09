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
import { MatIcon } from "@angular/material/icon";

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
    MatNativeDateModule,
    MatIcon
],
  templateUrl: './reportes.component.html',
  styleUrls: ['./reportes.component.css'],
  providers: [DatePipe]
})
export class ReportesComponent implements OnInit, AfterViewInit {

  fromDate: Date = new Date(new Date().setDate(new Date().getDate() - 7));
  toDate: Date = new Date();

  // 👉 TIPADO SIMPLE (SOLUCIONA EL ERROR)
  ocupacionChart?: Chart;
  franjaChart?: Chart;

  ocupacion: any = null;
  ingresos: any = null;
  abonosVencidos: any = null;

  ingresosMensuales: any[] = [];
  totalMensual = 0;

  ingresosAnuales: any[] = [];
  totalAnual = 0;

  constructor(private api: ReportesService, private dp: DatePipe) {}

  ngOnInit() {
    this.cargarDatos();
  }

  ngAfterViewInit() {
    this.initCharts();
  }

  // ======================================
  //  CHARTS
  // ======================================
  private initCharts(): void {
    const ocupacionCanvas = document.getElementById('ocupacionChart') as HTMLCanvasElement;
    const franjaCanvas = document.getElementById('franjaChart') as HTMLCanvasElement;

    // ------- LINE -------
    if (ocupacionCanvas) {
      this.ocupacionChart = new Chart(ocupacionCanvas, {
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
          scales: {
            y: {
              beginAtZero: true,
              suggestedMax: 100,
              ticks: { callback: (v: any) => `${v}%` }
            }
          }
        }
      } as any);
    }

    // ------- BAR -------
    if (franjaCanvas) {
      this.franjaChart = new Chart(franjaCanvas, {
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
          scales: {
            y: {
              beginAtZero: true,
              suggestedMax: 100,
              ticks: { callback: (v: any) => `${v}%` }
            }
          }
        }
      } as any);
    }
  }

  // ======================================
  //   DATOS
  // ======================================
  cargarDatos() {

    this.api.getOcupacion(this.fromDate, this.toDate).subscribe(res => {
      this.ocupacion = res;

      const datos = this.ocupacion?.ocupacionDiaria ?? [];

      if (this.ocupacionChart) {
        this.ocupacionChart.data.labels = datos.map((d: any) => d.fecha);

        // 👉 CAST NECESARIO
        (this.ocupacionChart.data.datasets[0].data as any) =
          datos.map((d: any) => d.porcentaje);

        this.ocupacionChart.update();
      }
    });

    this.api.getIngresos(this.fromDate, this.toDate).subscribe(r => this.ingresos = r);
    this.api.getAbonosVencidos(this.fromDate, this.toDate).subscribe(r => this.abonosVencidos = r);

    this.api.getOcupacionPorFranja(this.fromDate, this.toDate, 'HOUR')
      .subscribe((res: any[]) => {
        if (!this.franjaChart) return;

        this.franjaChart.data.labels = res.map(r => {
          const d = this.dp.transform(r.desde, 'HH:mm');
          const h = this.dp.transform(r.hasta, 'HH:mm');
          return `${d} - ${h}`;
        });

        (this.franjaChart.data.datasets[0].data as any) =
          res.map(r => r.ocupacionPromedio);

        this.franjaChart.update();
      });
  }

  cargarIngresosMensuales() {
    this.api.getIngresosMensuales(this.fromDate, this.toDate)
      .subscribe(res => {
        this.ingresosMensuales = res.items;
        this.totalMensual = res.totalGeneral;
      });
  }

  cargarIngresosAnuales() {
    this.api.getIngresosAnuales(this.fromDate, this.toDate)
      .subscribe(res => {
        this.ingresosAnuales = res.items;
        this.totalAnual = res.totalGeneral;
      });
  }
}
