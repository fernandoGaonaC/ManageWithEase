import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { Soporte } from './soporte';

describe('SoportePage', () => {
  let component: Soporte;
  let fixture: ComponentFixture<Soporte>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Soporte],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(Soporte);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
