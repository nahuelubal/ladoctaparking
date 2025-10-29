/* tslint:disable:no-unused-variable */

import { TestBed, async, inject } from '@angular/core/testing';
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
