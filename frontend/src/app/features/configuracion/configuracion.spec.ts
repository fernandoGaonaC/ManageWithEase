import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ConfiguracionFeature } from './configuracion';

describe('ConfiguracionFeature', () => {
  let component: ConfiguracionFeature;
  let fixture: ComponentFixture<ConfiguracionFeature>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ConfiguracionFeature],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(ConfiguracionFeature);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
