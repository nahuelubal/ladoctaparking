import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TicketBuscarComponent } from './tickets';

describe('Tickets', () => {
  let component: TicketBuscarComponent;
  let fixture: ComponentFixture<TicketBuscarComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TicketBuscarComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TicketBuscarComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
