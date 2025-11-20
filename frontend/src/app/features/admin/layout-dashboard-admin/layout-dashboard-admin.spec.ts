import { ComponentFixture, TestBed } from '@angular/core/testing';

import { LayoutDashboardAdmin } from './layout-dashboard-admin';

describe('LayoutDashboardAdmin', () => {
  let component: LayoutDashboardAdmin;
  let fixture: ComponentFixture<LayoutDashboardAdmin>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LayoutDashboardAdmin]
    })
    .compileComponents();

    fixture = TestBed.createComponent(LayoutDashboardAdmin);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
