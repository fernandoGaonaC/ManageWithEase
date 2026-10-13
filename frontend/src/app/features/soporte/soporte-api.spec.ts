import { TestBed } from '@angular/core/testing';
import { SoporteApi } from './soporte-api';

describe('SoporteApi', () => {
  let service: SoporteApi;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(SoporteApi);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
