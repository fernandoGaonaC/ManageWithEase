import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { CelulaDetalle } from './celula-detalle';

describe('CelulaDetalle', () => {
  let component: CelulaDetalle;
  let fixture: ComponentFixture<CelulaDetalle>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CelulaDetalle],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(CelulaDetalle);
    fixture.componentRef.setInput('idCelula', 1);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});