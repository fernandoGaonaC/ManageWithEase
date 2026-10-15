import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { CelulasFeature } from './celulas';

describe('CelulasFeature', () => {
  let component: CelulasFeature;
  let fixture: ComponentFixture<CelulasFeature>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CelulasFeature],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(CelulasFeature);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
