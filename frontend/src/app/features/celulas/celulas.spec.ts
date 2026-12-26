import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { PageEvent } from '@angular/material/paginator';
import { CelulasFeature } from './celulas';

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

describe('CelulasFeature', () => {
  let component: CelulasFeature;
  let fixture: ComponentFixture<CelulasFeature>;
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CelulasFeature],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(CelulasFeature);
    component = fixture.componentInstance;
    httpMock = TestBed.inject(HttpTestingController);
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('carga la página solicitada y actualiza el total', () => {
    const inicial = httpMock.expectOne(
      (req) => req.url.endsWith('/api/celula/paginado') && req.params.get('page') === '0',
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
      (req) => req.url.endsWith('/api/celula/paginado') && req.params.get('page') === '1',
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

  it('al cambiar el tamaño de página vuelve a la primera', () => {
    httpMock
      .expectOne((req) => req.url.endsWith('/api/celula/paginado'))
      .flush({
        content: [],
        totalElements: 25,
        totalPages: 3,
        number: 0,
        size: 10,
        first: true,
        last: false,
      });

    component.onPage({ pageIndex: 2, pageSize: 5, length: 25 } as PageEvent);

    const peticion = httpMock.expectOne(
      (req) => req.url.endsWith('/api/celula/paginado') && req.params.get('page') === '0',
    );
    expect(peticion.request.params.get('size')).toBe('5');

    peticion.flush({
      content: [],
      totalElements: 25,
      totalPages: 5,
      number: 0,
      size: 5,
      first: true,
      last: false,
    });

    expect(component.pageIndex()).toBe(0);
    expect(component.pageSize()).toBe(5);
  });

  it('debusca la búsqueda 300 ms, cancela la anterior y reinicia a página 0', async () => {
    httpMock
      .expectOne(
        (req) => req.url.endsWith('/api/celula/paginado') && req.params.get('page') === '0',
      )
      .flush({
        content: [],
        totalElements: 25,
        totalPages: 3,
        number: 0,
        size: 10,
        first: true,
        last: false,
      });

    component.onPage({ pageIndex: 1, pageSize: 10, length: 25 } as PageEvent);
    httpMock
      .expectOne(
        (req) => req.url.endsWith('/api/celula/paginado') && req.params.get('page') === '1',
      )
      .flush({
        content: [],
        totalElements: 25,
        totalPages: 3,
        number: 1,
        size: 10,
        first: false,
        last: false,
      });

    component.buscarControl.setValue('diseno');
    await new Promise((resolve) => setTimeout(resolve, 100));
    httpMock.expectNone((req) => req.url.endsWith('/api/celula/paginado') && req.params.has('q'));

    component.buscarControl.setValue('datos');
    await new Promise((resolve) => setTimeout(resolve, 350));

    const req = httpMock.expectOne(
      (r) => r.url.endsWith('/api/celula/paginado') && r.params.get('q') === 'datos',
    );
    expect(req.request.params.get('page')).toBe('0');
    req.flush(paginaVacia());
    httpMock.expectNone(
      (r) => r.url.endsWith('/api/celula/paginado') && r.params.get('q') === 'diseno',
    );
  });

  it('cancela la petición en curso con switchMap al cambiar la búsqueda', async () => {
    httpMock.expectOne((req) => req.url.endsWith('/api/celula/paginado')).flush(paginaVacia());

    component.buscarControl.setValue('diseno');
    await new Promise((resolve) => setTimeout(resolve, 350));
    const primera = httpMock.expectOne(
      (r) => r.url.endsWith('/api/celula/paginado') && r.params.get('q') === 'diseno',
    );

    component.buscarControl.setValue('datos');
    await new Promise((resolve) => setTimeout(resolve, 350));
    const segunda = httpMock.expectOne(
      (r) => r.url.endsWith('/api/celula/paginado') && r.params.get('q') === 'datos',
    );

    expect(primera.cancelled).toBe(true);
    segunda.flush(paginaVacia());
  });

  it('ignora búsquedas repetidas con distinctUntilChanged', async () => {
    httpMock.expectOne((req) => req.url.endsWith('/api/celula/paginado')).flush(paginaVacia());

    component.buscarControl.setValue('datos');
    await new Promise((resolve) => setTimeout(resolve, 350));
    httpMock
      .expectOne((r) => r.url.endsWith('/api/celula/paginado') && r.params.get('q') === 'datos')
      .flush(paginaVacia());

    component.buscarControl.setValue('datos');
    await new Promise((resolve) => setTimeout(resolve, 350));
    httpMock.expectNone((r) => r.url.endsWith('/api/celula/paginado') && r.params.has('q'));
  });

  it('envía filtros de tribu, líder y rango, y limpiar filtros los restablece', async () => {
    httpMock.expectOne((req) => req.url.endsWith('/api/celula/paginado')).flush(paginaVacia());

    component.filtrosForm.controls.tribu.setValue(2);
    const porTribu = httpMock.expectOne(
      (r) => r.url.endsWith('/api/celula/paginado') && r.params.get('tribu') === '2',
    );
    expect(porTribu.request.params.get('page')).toBe('0');
    porTribu.flush(paginaVacia());

    component.filtrosForm.controls.lider.setValue(7);
    const porLider = httpMock.expectOne(
      (r) =>
        r.url.endsWith('/api/celula/paginado') &&
        r.params.get('tribu') === '2' &&
        r.params.get('lider') === '7',
    );
    porLider.flush(paginaVacia());

    component.filtrosForm.controls.talentoRequeridoMin.setValue(5);
    component.filtrosForm.controls.talentoRequeridoMax.setValue(10);
    await new Promise((resolve) => setTimeout(resolve, 350));

    const porRango = httpMock.expectOne(
      (r) =>
        r.url.endsWith('/api/celula/paginado') &&
        r.params.get('tribu') === '2' &&
        r.params.get('lider') === '7' &&
        r.params.get('talentoRequeridoMin') === '5' &&
        r.params.get('talentoRequeridoMax') === '10',
    );
    porRango.flush(paginaVacia());

    fixture.detectChanges();
    expect(component.hayFiltrosActivos()).toBe(true);
    expect(fixture.nativeElement.textContent).toContain(
      'No se encontraron células con los filtros aplicados.',
    );

    component.limpiarFiltros();
    const limpia = httpMock.expectOne(
      (r) =>
        r.url.endsWith('/api/celula/paginado') &&
        !r.params.has('tribu') &&
        !r.params.has('lider') &&
        !r.params.has('talentoRequeridoMin') &&
        !r.params.has('talentoRequeridoMax') &&
        !r.params.has('q'),
    );
    expect(limpia.request.params.get('page')).toBe('0');
    limpia.flush(paginaVacia());

    expect(component.hayFiltrosActivos()).toBe(false);
    expect(component.filtrosForm.controls.tribu.value).toBeNull();
    expect(component.filtrosForm.controls.lider.value).toBeNull();
    expect(component.filtrosForm.controls.talentoRequeridoMin.value).toBeNull();
    expect(component.filtrosForm.controls.talentoRequeridoMax.value).toBeNull();
  });
});
