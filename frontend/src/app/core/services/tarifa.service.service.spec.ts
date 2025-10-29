/* tslint:disable:no-unused-variable */

import { TestBed, async, inject } from '@angular/core/testing';
import { Tarifa.serviceService } from './tarifa.service.service';

describe('Service: Tarifa.service', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [Tarifa.serviceService]
    });
  });

  it('should ...', inject([Tarifa.serviceService], (service: Tarifa.serviceService) => {
    expect(service).toBeTruthy();
  }));
});
