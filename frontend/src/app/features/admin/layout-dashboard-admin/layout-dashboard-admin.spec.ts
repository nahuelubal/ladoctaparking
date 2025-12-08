import { ComponentFixture, TestBed } from '@angular/core/testing';
import {LayoutDashboardAdminComponent} from './layout-dashboard-admin';


describe('LayoutDashboardAdminComponent', () => {
  let component: LayoutDashboardAdminComponent;
  let fixture: ComponentFixture<LayoutDashboardAdminComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LayoutDashboardAdminComponent]
    })
      .compileComponents();

    fixture = TestBed.createComponent(LayoutDashboardAdminComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
