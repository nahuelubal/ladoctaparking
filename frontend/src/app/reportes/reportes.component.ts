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
  ingresos: any = null;
  abonosVencidos: any = null;

  ingresosMensuales: any[] = [];
  totalMensual: number = 0;

  ingresosAnuales: any[] = [];
  totalAnual: number = 0;

  // 🎯 TIPO CORRECTO PARA CHART.JS
  private ocupacionChart?: Chart<"line", number[], string>;
  private franjaChart?: Chart<"bar", number[], string>;

  constructor(private api: ReportesService, private dp: DatePipe) {}

  ngOnInit(): void {
    this.cargarDatos();
  }

  ngAfterViewInit(): void {
    this.initCharts();
  }

  // ====================== CHARTS ======================
  private initCharts(): void {
    const ocupacionCtx = document.getElementById('ocupacionChart') as HTMLCanvasElement;
    const franjaCtx = document.getElementById('franjaChart') as HTMLCanvasElement;

    // === OCUPACIÓN DIARIA ===
    this.ocupacionChart = new Chart<"line", number[], string>(ocupacionCtx, {
      type: 'line',
      data: {
        labels: [] as string[],
        datasets: [{
          label: 'Ocupación (%)',
          data: [] as number[],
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
            suggestedMax: 30,
            ticks: { callback: v => v + '%' }
          }
        }
      }
    });

    // === OCUPACIÓN POR FRANJA ===
    this.franjaChart = new Chart<"bar", number[], string>(franjaCtx, {
      type: 'bar',
      data: {
        labels: [] as string[],
        datasets: [{
          label: 'Ocupación promedio (%)',
          data: [] as number[],
          backgroundColor: '#0077cc'
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        scales: {
          y: {
            beginAtZero: true,
            suggestedMax: 30,
            ticks: { callback: v => v + '%' }
          }
        }
      }
    });
  }

  // ====================== CARGAR DATOS ======================
  cargarDatos(): void {

    // === OCUPACIÓN DIARIA ===
    this.api.getOcupacion(this.fromDate, this.toDate).subscribe(res => {
      this.ocupacion = res as OcupacionDTO;

      if (this.ocupacionChart && this.ocupacion) {
        const datos = this.ocupacion.ocupacionDiaria;

        this.ocupacionChart.data.labels = datos.map(d => d.fecha);
        this.ocupacionChart.data.datasets[0].data = datos.map(d => d.porcentaje);

        this.ocupacionChart.update();
      }
    });

    // === INGRESOS DIARIOS ===
    this.api.getIngresos(this.fromDate, this.toDate).subscribe(res => {
      this.ingresos = res;
    });

    // === ABONOS VENCIDOS ===
    this.api.getAbonosVencidos(this.fromDate, this.toDate).subscribe(res => {
      this.abonosVencidos = res;
    });

    // === OCUPACIÓN POR FRANJA ===
    this.api.getOcupacionPorFranja(this.fromDate, this.toDate, 'HOUR')
      .subscribe((res: any[]) => {

        if (this.franjaChart) {

          this.franjaChart.data.labels = res.map(r => {
            const desde = this.dp.transform(r.desde, 'HH:mm');
            const hasta = this.dp.transform(r.hasta, 'HH:mm');
            return `${desde} - ${hasta}`;
          });

          this.franjaChart.data.datasets[0].data = res.map(r => r.ocupacionPromedio);

          this.franjaChart.update();
        }
      });
  }

  // ====================== INGRESOS MENSUALES ======================
  cargarIngresosMensuales(): void {
    this.api.getIngresosMensuales(this.fromDate, this.toDate).subscribe(res => {
      this.ingresosMensuales = res.items;
      this.totalMensual = res.totalGeneral;
    });
  }

  // ====================== INGRESOS ANUALES ======================
  cargarIngresosAnuales(): void {
    this.api.getIngresosAnuales(this.fromDate, this.toDate).subscribe(res => {
      this.ingresosAnuales = res.items;
      this.totalAnual = res.totalGeneral;
    });
  }
}
