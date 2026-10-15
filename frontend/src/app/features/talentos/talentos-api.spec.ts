import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TalentoApi } from './talentos-api';

describe('TalentoApi', () => {
  let service: TalentoApi;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(TalentoApi);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
