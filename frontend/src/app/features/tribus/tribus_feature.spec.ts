import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TribusFeature } from './tribus_feature';

describe('TribusFeature', () => {
  let component: TribusFeature;
  let fixture: ComponentFixture<TribusFeature>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TribusFeature],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(TribusFeature);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
