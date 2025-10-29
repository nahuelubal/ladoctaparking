import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SalidaDialog } from './salida-dialog';

describe('SalidaDialog', () => {
  let component: SalidaDialog;
  let fixture: ComponentFixture<SalidaDialog>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SalidaDialog]
    })
    .compileComponents();

    fixture = TestBed.createComponent(SalidaDialog);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
