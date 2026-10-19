import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { DetalleApi } from './detalle-api';

describe('DetalleApi', () => {
  let service: DetalleApi;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(DetalleApi);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
