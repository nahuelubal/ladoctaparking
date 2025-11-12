import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DialogEmpleado } from './dialog-empleado';

describe('DialogEmpleado', () => {
  let component: DialogEmpleado;
  let fixture: ComponentFixture<DialogEmpleado>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DialogEmpleado]
    })
    .compileComponents();

    fixture = TestBed.createComponent(DialogEmpleado);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
