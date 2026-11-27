import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { OcupacionEmpresaChart } from './ocupacion-empresa-chart';

describe('OcupacionEmpresaChart', () => {
  let component: OcupacionEmpresaChart;
  let fixture: ComponentFixture<OcupacionEmpresaChart>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [OcupacionEmpresaChart],
      providers: [provideNoopAnimations()],
    }).compileComponents();

    fixture = TestBed.createComponent(OcupacionEmpresaChart);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('traduce los conteos del backend a series apiladas', () => {
    fixture.componentRef.setInput('empresas', [
      {
        empresa: 'ACME',
        totalTalentos: 4,
        ocupacionPromedio: 62.5,
        disponibles: 1,
        optimos: 2,
        sobrecargados: 1,
      },
    ]);
    fixture.detectChanges();

    expect(component.data()).toEqual([
      {
        name: 'ACME',
        series: [
          { name: 'Disponible (<50%)', value: 1 },
          { name: 'Óptima (50-85%)', value: 2 },
          { name: 'Sobrecargada (>85%)', value: 1 },
        ],
      },
    ]);
  });
});
