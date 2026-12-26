import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TalentoApi } from './talentos-api';
import { API_BASE_URL } from '../../core/api.config';

describe('TalentoApi', () => {
  let service: TalentoApi;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(TalentoApi);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('getTalentosPaginados envía page, size y sort', () => {
    service.getTalentosPaginados(2, 10).subscribe();

    const req = httpMock.expectOne((r) => r.url === `${API_BASE_URL}/api/talentos/paginado`);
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

  it('getTalentosPaginados envía los filtros activos como parámetros', () => {
    service
      .getTalentosPaginados(0, 10, 'id,asc', {
        q: ' MARIA ',
        empresa: 'Acme',
        cargo: 'Analista',
        rol: 'Backend',
        ocupacionMin: 10.5,
        ocupacionMax: 80.25,
      })
      .subscribe();

    const req = httpMock.expectOne((r) => r.url === `${API_BASE_URL}/api/talentos/paginado`);
    expect(req.request.params.get('q')).toBe('MARIA');
    expect(req.request.params.get('empresa')).toBe('Acme');
    expect(req.request.params.get('cargo')).toBe('Analista');
    expect(req.request.params.get('rol')).toBe('Backend');
    expect(req.request.params.get('ocupacionMin')).toBe('10.5');
    expect(req.request.params.get('ocupacionMax')).toBe('80.25');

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

  it('getTalentosPaginados omite filtros vacíos', () => {
    service.getTalentosPaginados(0, 10, 'id,asc', { q: '   ' }).subscribe();

    const req = httpMock.expectOne((r) => r.url === `${API_BASE_URL}/api/talentos/paginado`);
    expect(req.request.params.has('q')).toBe(false);
    expect(req.request.params.has('empresa')).toBe(false);
    expect(req.request.params.has('ocupacionMin')).toBe(false);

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

  it('getEmpresasFiltro consulta los valores existentes', () => {
    service.getEmpresasFiltro().subscribe();

    const req = httpMock.expectOne(`${API_BASE_URL}/api/talentos/filtros/empresas`);
    expect(req.request.method).toBe('GET');
    req.flush(['Acme', 'Globant']);
  });
});
