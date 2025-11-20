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

interface OcupacionDTO {
  capacidadTotal: number;
  ocupados: number;
  libres: number;
  porcentaje: number;
  ocupacionDiaria: { fecha: string; ocupados: number; porcentaje: number }[];
}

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

  ocupacion: OcupacionDTO | null = null;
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

    // 🔵 GRÁFICO DE OCUPACIÓN DIARIA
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
        scales: {
          y: {
            beginAtZero: true,
            suggestedMax: 30,  // 🔥 ESCALA AMPLIFICADA
            ticks: {
              callback: (value) => value + '%'
            }
          }
        }
      }
    });

    // 🔵 GRÁFICO POR FRANJA HORARIA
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
        scales: {
          y: {
            beginAtZero: true,
            suggestedMax: 30,   // 🔥 Igual amplificación
            ticks: {
              callback: (value) => value + '%'
            }
          }
        }
      }
    });
  }

  cargarDatos(): void {

    // === 🟦 OCUPACIÓN ===
    this.api.getOcupacion(this.fromDate, this.toDate).subscribe(res => {
      this.ocupacion = res as OcupacionDTO;

      if (this.ocupacionChart) {
        const datos = this.ocupacion?.ocupacionDiaria ?? [];

        this.ocupacionChart.data.labels = datos.map(d => d.fecha);
        (this.ocupacionChart.data.datasets[0].data as number[]) = datos.map(d => d.porcentaje);

        this.ocupacionChart.update();
      }
    });

    // === 💰 INGRESOS ===
    this.api.getIngresos(this.fromDate, this.toDate).subscribe(res => {
      this.ingresos = res;
    });

    // === ⚠️ ABONOS VENCIDOS ===
    this.api.getAbonosVencidos(this.fromDate, this.toDate).subscribe(res => {
      this.abonosVencidos = res;
    });

    // === ⏰ OCUPACIÓN POR FRANJA ===
    this.api.getOcupacionPorFranja(this.fromDate, this.toDate, 'HOUR').subscribe((res: any[]) => {

      if (this.franjaChart) {
        this.franjaChart.data.labels = res.map((f: any) => {
          const desde = this.dp.transform(f.desde, 'HH:mm');
          const hasta = this.dp.transform(f.hasta, 'HH:mm');
          return `${desde} - ${hasta}`;
        });

        (this.franjaChart.data.datasets[0].data as number[]) = res.map((f: any) => f.ocupacionPromedio);

        this.franjaChart.update();
      }
    });
  }
}
