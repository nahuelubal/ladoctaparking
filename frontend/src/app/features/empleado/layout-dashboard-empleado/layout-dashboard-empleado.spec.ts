import { ComponentFixture, TestBed } from '@angular/core/testing';
import {LayoutDashboardEmpleadoComponent} from './layout-dashboard-empleado';


describe('LayoutDashboardEmpleadoComponent', () => {
  let component: LayoutDashboardEmpleadoComponent;
  let fixture: ComponentFixture<LayoutDashboardEmpleadoComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LayoutDashboardEmpleadoComponent]
    }).compileComponents();

    fixture = TestBed.createComponent(LayoutDashboardEmpleadoComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
