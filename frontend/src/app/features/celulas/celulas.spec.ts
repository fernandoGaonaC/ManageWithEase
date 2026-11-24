import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { PageEvent } from '@angular/material/paginator';
import { CelulasFeature } from './celulas';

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
});
