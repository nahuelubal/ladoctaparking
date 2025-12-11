/* tslint:disable:no-unused-variable */

import { TestBed, inject } from '@angular/core/testing';
import { AbonoService } from './abono.service';

describe('Service: Abono', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [AbonoService]
    });
  });

  it('should ...', inject([AbonoService], (service: AbonoService) => {
    expect(service).toBeTruthy();
  }));
});
