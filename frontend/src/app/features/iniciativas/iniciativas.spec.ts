import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { PageEvent } from '@angular/material/paginator';
import { IniciativasFeature } from './iniciativas';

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

describe('IniciativasFeature', () => {
  let component: IniciativasFeature;
  let fixture: ComponentFixture<IniciativasFeature>;
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [IniciativasFeature],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(IniciativasFeature);
    component = fixture.componentInstance;
    httpMock = TestBed.inject(HttpTestingController);
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('carga la página solicitada y actualiza el total', () => {
    const inicial = httpMock.expectOne(
      (req) => req.url.endsWith('/api/iniciativa/paginado') && req.params.get('page') === '0',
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
      (req) => req.url.endsWith('/api/iniciativa/paginado') && req.params.get('page') === '1',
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
      .expectOne((req) => req.url.endsWith('/api/iniciativa/paginado'))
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
      (req) => req.url.endsWith('/api/iniciativa/paginado') && req.params.get('page') === '0',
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

  it('carga los estados de iniciativa desde el catálogo', () => {
    const catalogo = httpMock.expectOne(
      (req) => req.url.endsWith('/api/catalogos') && req.params.get('tipo') === 'ESTADO_INICIATIVA',
    );
    catalogo.flush([
      { id: 1, tipo: 'ESTADO_INICIATIVA', valor: 'Nueva', orden: 0, activo: true },
      { id: 2, tipo: 'ESTADO_INICIATIVA', valor: 'Completada', orden: 1, activo: true },
    ]);

    fixture.detectChanges();
    expect(component.estados().map((estado) => estado.valor)).toEqual(['Nueva', 'Completada']);
  });

  it('debusca la búsqueda 300 ms, cancela la anterior y reinicia a página 0', async () => {
    httpMock
      .expectOne(
        (req) => req.url.endsWith('/api/iniciativa/paginado') && req.params.get('page') === '0',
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
        (req) => req.url.endsWith('/api/iniciativa/paginado') && req.params.get('page') === '1',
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

    component.buscarControl.setValue('migracion');
    await new Promise((resolve) => setTimeout(resolve, 100));
    httpMock.expectNone(
      (req) => req.url.endsWith('/api/iniciativa/paginado') && req.params.has('q'),
    );

    component.buscarControl.setValue('reportes');
    await new Promise((resolve) => setTimeout(resolve, 350));

    const req = httpMock.expectOne(
      (r) => r.url.endsWith('/api/iniciativa/paginado') && r.params.get('q') === 'reportes',
    );
    expect(req.request.params.get('page')).toBe('0');
    req.flush(paginaVacia());
    httpMock.expectNone(
      (r) => r.url.endsWith('/api/iniciativa/paginado') && r.params.get('q') === 'migracion',
    );
  });

  it('cancela la petición en curso con switchMap al cambiar la búsqueda', async () => {
    httpMock.expectOne((req) => req.url.endsWith('/api/iniciativa/paginado')).flush(paginaVacia());

    component.buscarControl.setValue('migracion');
    await new Promise((resolve) => setTimeout(resolve, 350));
    const primera = httpMock.expectOne(
      (r) => r.url.endsWith('/api/iniciativa/paginado') && r.params.get('q') === 'migracion',
    );

    component.buscarControl.setValue('reportes');
    await new Promise((resolve) => setTimeout(resolve, 350));
    const segunda = httpMock.expectOne(
      (r) => r.url.endsWith('/api/iniciativa/paginado') && r.params.get('q') === 'reportes',
    );

    expect(primera.cancelled).toBe(true);
    segunda.flush(paginaVacia());
  });

  it('ignora búsquedas repetidas con distinctUntilChanged', async () => {
    httpMock.expectOne((req) => req.url.endsWith('/api/iniciativa/paginado')).flush(paginaVacia());

    component.buscarControl.setValue('reportes');
    await new Promise((resolve) => setTimeout(resolve, 350));
    httpMock
      .expectOne(
        (r) => r.url.endsWith('/api/iniciativa/paginado') && r.params.get('q') === 'reportes',
      )
      .flush(paginaVacia());

    component.buscarControl.setValue('reportes');
    await new Promise((resolve) => setTimeout(resolve, 350));
    component.buscarControl.setValue('  reportes  ');
    await new Promise((resolve) => setTimeout(resolve, 350));
    httpMock.expectNone((r) => r.url.endsWith('/api/iniciativa/paginado') && r.params.has('q'));
  });

  it('envía filtros de estado, célula y líder, y limpiar filtros los restablece', async () => {
    httpMock.expectOne((req) => req.url.endsWith('/api/iniciativa/paginado')).flush(paginaVacia());

    component.filtrosForm.controls.estados.setValue(['Nueva', 'Completada']);
    const porEstados = httpMock.expectOne(
      (r) => r.url.endsWith('/api/iniciativa/paginado') && r.params.has('estado'),
    );
    expect(porEstados.request.params.getAll('estado')).toEqual(['Nueva', 'Completada']);
    expect(porEstados.request.params.get('page')).toBe('0');
    porEstados.flush(paginaVacia());

    component.filtrosForm.controls.celula.setValue(3);
    const porCelula = httpMock.expectOne(
      (r) =>
        r.url.endsWith('/api/iniciativa/paginado') &&
        r.params.get('celula') === '3' &&
        (r.params.getAll('estado') ?? []).join(',') === 'Nueva,Completada',
    );
    porCelula.flush(paginaVacia());

    component.filtrosForm.controls.lider.setValue(7);
    const porLider = httpMock.expectOne(
      (r) =>
        r.url.endsWith('/api/iniciativa/paginado') &&
        r.params.get('celula') === '3' &&
        r.params.get('lider') === '7',
    );
    porLider.flush(paginaVacia());

    fixture.detectChanges();
    expect(component.hayFiltrosActivos()).toBe(true);
    expect(fixture.nativeElement.textContent).toContain(
      'No se encontraron iniciativas con los filtros aplicados.',
    );

    component.limpiarFiltros();
    const limpia = httpMock.expectOne(
      (r) =>
        r.url.endsWith('/api/iniciativa/paginado') &&
        !r.params.has('estado') &&
        !r.params.has('celula') &&
        !r.params.has('lider') &&
        !r.params.has('q'),
    );
    expect(limpia.request.params.get('page')).toBe('0');
    limpia.flush(paginaVacia());

    expect(component.hayFiltrosActivos()).toBe(false);
    expect(component.filtrosForm.controls.estados.value).toEqual([]);
    expect(component.filtrosForm.controls.celula.value).toBeNull();
    expect(component.filtrosForm.controls.lider.value).toBeNull();
  });
});
