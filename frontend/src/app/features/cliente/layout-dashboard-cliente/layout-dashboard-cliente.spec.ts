import { ComponentFixture, TestBed } from '@angular/core/testing';

import { LayoutDashboardCliente } from './layout-dashboard-cliente';

describe('LayoutDashboardCliente', () => {
  let component: LayoutDashboardCliente;
  let fixture: ComponentFixture<LayoutDashboardCliente>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LayoutDashboardCliente]
    })
    .compileComponents();

    fixture = TestBed.createComponent(LayoutDashboardCliente);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
