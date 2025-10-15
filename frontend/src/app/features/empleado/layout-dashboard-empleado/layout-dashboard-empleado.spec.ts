import { ComponentFixture, TestBed } from '@angular/core/testing';

import { LayoutDashboardEmpleado } from './layout-dashboard-empleado';

describe('LayoutDashboardEmpleado', () => {
  let component: LayoutDashboardEmpleado;
  let fixture: ComponentFixture<LayoutDashboardEmpleado>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LayoutDashboardEmpleado]
    })
    .compileComponents();

    fixture = TestBed.createComponent(LayoutDashboardEmpleado);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
