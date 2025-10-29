import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MapaParking } from './mapa-parking';

describe('MapaParking', () => {
  let component: MapaParking;
  let fixture: ComponentFixture<MapaParking>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MapaParking]
    })
    .compileComponents();

    fixture = TestBed.createComponent(MapaParking);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
