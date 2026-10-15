import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TribuApi } from './tribu-api';

describe('TribuApi', () => {
  let service: TribuApi;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(TribuApi);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
