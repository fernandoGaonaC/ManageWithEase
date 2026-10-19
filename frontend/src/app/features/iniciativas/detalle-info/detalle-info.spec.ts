import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { DetalleInfo } from './detalle-info';

describe('DetalleInfo', () => {
  let component: DetalleInfo;
  let fixture: ComponentFixture<DetalleInfo>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DetalleInfo],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(DetalleInfo);
    fixture.componentRef.setInput('idIniciativa', 1);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
