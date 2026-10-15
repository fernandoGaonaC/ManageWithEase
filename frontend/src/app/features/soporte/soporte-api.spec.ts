import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { SoporteApi } from './soporte-api';

describe('SoporteApi', () => {
  let service: SoporteApi;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(SoporteApi);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
