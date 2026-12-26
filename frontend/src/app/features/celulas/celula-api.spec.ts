import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { CelulaApi } from './celula-api';
import { API_BASE_URL } from '../../core/api.config';

describe('CelulaApi', () => {
  let service: CelulaApi;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(CelulaApi);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('getCelulasPaginadas envía page, size y sort', () => {
    service.getCelulasPaginadas(2, 10).subscribe();

    const req = httpMock.expectOne((r) => r.url === `${API_BASE_URL}/api/celula/paginado`);
    expect(req.request.method).toBe('GET');
    expect(req.request.params.get('page')).toBe('2');
    expect(req.request.params.get('size')).toBe('10');
    expect(req.request.params.get('sort')).toBe('id_celula,asc');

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

  it('getCelulasPaginadas envía los filtros activos como parámetros', () => {
    service
      .getCelulasPaginadas(0, 10, 'id_celula,asc', {
        q: ' DISENO ',
        tribu: 2,
        lider: 7,
        talentoRequeridoMin: 3,
        talentoRequeridoMax: 12,
      })
      .subscribe();

    const req = httpMock.expectOne((r) => r.url === `${API_BASE_URL}/api/celula/paginado`);
    expect(req.request.params.get('q')).toBe('DISENO');
    expect(req.request.params.get('tribu')).toBe('2');
    expect(req.request.params.get('lider')).toBe('7');
    expect(req.request.params.get('talentoRequeridoMin')).toBe('3');
    expect(req.request.params.get('talentoRequeridoMax')).toBe('12');

    req.flush({
      content: [],
      totalElements: 0,
      totalPages: 0,
      number: 0,
      size: 10,
      first: true,
      last: true,
    });
  });

  it('getCelulasPaginadas omite filtros vacíos', () => {
    service.getCelulasPaginadas(0, 10, 'id_celula,asc', { q: '   ' }).subscribe();

    const req = httpMock.expectOne((r) => r.url === `${API_BASE_URL}/api/celula/paginado`);
    expect(req.request.params.has('q')).toBe(false);
    expect(req.request.params.has('tribu')).toBe(false);
    expect(req.request.params.has('lider')).toBe(false);
    expect(req.request.params.has('talentoRequeridoMin')).toBe(false);
    expect(req.request.params.has('talentoRequeridoMax')).toBe(false);

    req.flush({
      content: [],
      totalElements: 0,
      totalPages: 0,
      number: 0,
      size: 10,
      first: true,
      last: true,
    });
  });
});
