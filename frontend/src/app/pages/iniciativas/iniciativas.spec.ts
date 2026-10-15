import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { Iniciativas } from './iniciativas';

describe('IniciativasPage', () => {
  let component: Iniciativas;
  let fixture: ComponentFixture<Iniciativas>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Iniciativas],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(Iniciativas);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
