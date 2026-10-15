import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { Celulas } from './celulas';

describe('CelulasPage', () => {
  let component: Celulas;
  let fixture: ComponentFixture<Celulas>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Celulas],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(Celulas);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
