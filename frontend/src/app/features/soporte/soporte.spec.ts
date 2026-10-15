import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { SoporteFeature } from './soporte';

describe('SoporteFeature', () => {
  let component: SoporteFeature;
  let fixture: ComponentFixture<SoporteFeature>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SoporteFeature],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(SoporteFeature);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
