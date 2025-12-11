import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ComprobantePagoDialog } from './comprobante-pago-dialog';

describe('ComprobantePagoDialog', () => {
  let component: ComprobantePagoDialog;
  let fixture: ComponentFixture<ComprobantePagoDialog>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ComprobantePagoDialog]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ComprobantePagoDialog);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
