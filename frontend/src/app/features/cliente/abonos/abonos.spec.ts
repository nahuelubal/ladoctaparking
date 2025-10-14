import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Abonos } from './abonos';

describe('Abonos', () => {
  let component: Abonos;
  let fixture: ComponentFixture<Abonos>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Abonos]
    })
    .compileComponents();

    fixture = TestBed.createComponent(Abonos);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
