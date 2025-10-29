import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AbonoDialogComponent } from './abono-dialog';

describe('AbonoDialog', () => {
  let component: AbonoDialogComponent;
  let fixture: ComponentFixture<AbonoDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AbonoDialogComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AbonoDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
