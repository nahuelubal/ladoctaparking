import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TicketSalidaInfo } from './ticket-salida-info';

describe('TicketSalidaInfo', () => {
  let component: TicketSalidaInfo;
  let fixture: ComponentFixture<TicketSalidaInfo>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TicketSalidaInfo]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TicketSalidaInfo);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
