import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { CatalogoApi } from './catalogo-api';

describe('CatalogoApi', () => {
  let service: CatalogoApi;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(CatalogoApi);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
