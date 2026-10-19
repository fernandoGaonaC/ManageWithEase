import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { IniciativaDetallePage } from './iniciativa-detalle';

describe('IniciativaDetallePage', () => {
  let component: IniciativaDetallePage;
  let fixture: ComponentFixture<IniciativaDetallePage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [IniciativaDetallePage],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(IniciativaDetallePage);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
