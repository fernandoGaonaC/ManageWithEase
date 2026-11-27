import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { IniciativaApi } from './iniciativa-api';
import { API_BASE_URL } from '../../core/api.config';

describe('IniciativaApi', () => {
  let service: IniciativaApi;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(IniciativaApi);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('getIniciativasPaginadas envía page, size y sort', () => {
    service.getIniciativasPaginadas(2, 10).subscribe();

    const req = httpMock.expectOne(
      (r) => r.url === `${API_BASE_URL}/api/iniciativa/paginado`,
    );
    expect(req.request.method).toBe('GET');
    expect(req.request.params.get('page')).toBe('2');
    expect(req.request.params.get('size')).toBe('10');
    expect(req.request.params.get('sort')).toBe('id,asc');

    req.flush({
      content: [],
      totalElements: 0,
      totalPages: 0,
      number: 2,
      size: 10,
      first: false,
      last: true,
    });
  });
});
