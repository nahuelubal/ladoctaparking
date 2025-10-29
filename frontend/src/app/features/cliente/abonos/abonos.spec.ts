import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AbonosComponent } from './abonos';

describe('Abonos', () => {
  let component: AbonosComponent;
  let fixture: ComponentFixture<AbonosComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AbonosComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AbonosComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
