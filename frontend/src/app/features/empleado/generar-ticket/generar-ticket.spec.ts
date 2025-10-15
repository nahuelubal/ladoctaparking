import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GenerarTicket } from './generar-ticket';

describe('GenerarTicket', () => {
  let component: GenerarTicket;
  let fixture: ComponentFixture<GenerarTicket>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GenerarTicket]
    })
    .compileComponents();

    fixture = TestBed.createComponent(GenerarTicket);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
