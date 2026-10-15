import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { IniciativasFeature } from './iniciativas';

describe('IniciativasFeature', () => {
  let component: IniciativasFeature;
  let fixture: ComponentFixture<IniciativasFeature>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [IniciativasFeature],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(IniciativasFeature);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
