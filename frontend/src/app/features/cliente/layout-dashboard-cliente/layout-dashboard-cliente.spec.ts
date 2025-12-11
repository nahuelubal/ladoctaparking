import { ComponentFixture, TestBed } from '@angular/core/testing';
import {LayoutDashboardClienteComponent} from './layout-dashboard-cliente';

describe('LayoutDashboardClienteComponent', () => {
  let component: LayoutDashboardClienteComponent;
  let fixture: ComponentFixture<LayoutDashboardClienteComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LayoutDashboardClienteComponent]
    }).compileComponents();

    fixture = TestBed.createComponent(LayoutDashboardClienteComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

