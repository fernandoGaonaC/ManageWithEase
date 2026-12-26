import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { PageEvent } from '@angular/material/paginator';
import { TalentosFeature } from './talentos';

function paginaVacia(overrides: Record<string, unknown> = {}) {
  return {
    content: [],
    totalElements: 0,
    totalPages: 0,
    number: 0,
    size: 10,
    first: true,
    last: true,
    ...overrides,
  };
}

describe('TalentosFeature', () => {
  let component: TalentosFeature;
  let fixture: ComponentFixture<TalentosFeature>;
  let httpMock: HttpTestingController;

  const flushOpciones = () => {
    httpMock.expectOne((r) => r.url.endsWith('/api/talentos/filtros/empresas')).flush([]);
    httpMock.expectOne((r) => r.url.endsWith('/api/talentos/cargo')).flush([]);
    httpMock.expectOne((r) => r.url.endsWith('/api/talentos/rol')).flush([]);
    httpMock
      .expectOne((r) => r.url.endsWith('/api/kpi/ocupacion-empresa'))
      .flush({
        empresas: [],
        promedioGeneral: 0,
      });
  };

  const flushInicial = (pagina = paginaVacia()) => {
    const inicial = httpMock.expectOne(
      (req) => req.url.endsWith('/api/talentos/paginado') && !req.params.has('q'),
    );
    inicial.flush(pagina);
    flushOpciones();
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TalentosFeature],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(TalentosFeature);
    component = fixture.componentInstance;
    httpMock = TestBed.inject(HttpTestingController);
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('carga la página solicitada y actualiza el total', () => {
    const inicial = httpMock.expectOne(
      (req) => req.url.endsWith('/api/talentos/paginado') && req.params.get('page') === '0',
    );
    inicial.flush({
      content: [],
      totalElements: 25,
      totalPages: 3,
      number: 0,
      size: 10,
      first: true,
      last: false,
    });

    expect(component.total()).toBe(25);

    component.onPage({ pageIndex: 1, pageSize: 10, length: 25 } as PageEvent);

    const segunda = httpMock.expectOne(
      (req) => req.url.endsWith('/api/talentos/paginado') && req.params.get('page') === '1',
    );
    segunda.flush({
      content: [],
      totalElements: 25,
      totalPages: 3,
      number: 1,
      size: 10,
      first: false,
      last: false,
    });

    expect(component.pageIndex()).toBe(1);
  });

  it('debusca la búsqueda 300 ms, usa switchMap y reinicia a página 0', async () => {
    flushInicial();

    component.buscarControl.setValue('ana');
    await new Promise((resolve) => setTimeout(resolve, 100));
    httpMock.expectNone((req) => req.url.endsWith('/api/talentos/paginado') && req.params.has('q'));

    component.buscarControl.setValue('andres');
    await new Promise((resolve) => setTimeout(resolve, 350));

    const req = httpMock.expectOne(
      (r) => r.url.endsWith('/api/talentos/paginado') && r.params.get('q') === 'andres',
    );
    expect(req.request.params.get('page')).toBe('0');
    req.flush(paginaVacia());
    httpMock.expectNone(
      (req) => req.url.endsWith('/api/talentos/paginado') && req.params.get('q') === 'ana',
    );
  });

  it('ignora búsquedas repetidas con distinctUntilChanged', async () => {
    flushInicial();

    component.buscarControl.setValue('ana');
    await new Promise((resolve) => setTimeout(resolve, 350));
    httpMock
      .expectOne((r) => r.url.endsWith('/api/talentos/paginado') && r.params.get('q') === 'ana')
      .flush(paginaVacia());

    component.buscarControl.setValue('ana');
    await new Promise((resolve) => setTimeout(resolve, 350));
    httpMock.expectNone((r) => r.url.endsWith('/api/talentos/paginado'));
  });

  it('envía filtros de empresa y rango de ocupación, y limpiar filtros los restablece', async () => {
    flushInicial();

    component.filtrosForm.controls.empresa.setValue('Acme');
    const porEmpresa = httpMock.expectOne(
      (r) => r.url.endsWith('/api/talentos/paginado') && r.params.get('empresa') === 'Acme',
    );
    expect(porEmpresa.request.params.get('page')).toBe('0');
    porEmpresa.flush(paginaVacia());

    component.filtrosForm.controls.ocupacionMin.setValue(33.34);
    await new Promise((resolve) => setTimeout(resolve, 350));
    const porRango = httpMock.expectOne(
      (r) =>
        r.url.endsWith('/api/talentos/paginado') &&
        r.params.get('empresa') === 'Acme' &&
        r.params.get('ocupacionMin') === '33.34',
    );
    porRango.flush(paginaVacia({ totalElements: 0 }));
    fixture.detectChanges();

    expect(component.hayFiltrosActivos()).toBe(true);
    expect(fixture.nativeElement.textContent).toContain(
      'No se encontraron talentos con los filtros aplicados.',
    );

    component.limpiarFiltros();
    const limpia = httpMock.expectOne(
      (r) =>
        r.url.endsWith('/api/talentos/paginado') &&
        !r.params.has('empresa') &&
        !r.params.has('ocupacionMin'),
    );
    expect(limpia.request.params.get('page')).toBe('0');
    limpia.flush(paginaVacia());

    expect(component.hayFiltrosActivos()).toBe(false);
    expect(component.filtrosForm.controls.empresa.value).toBe('');
    expect(component.filtrosForm.controls.ocupacionMin.value).toBeNull();
  });
});
