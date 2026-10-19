import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { TalentoInfo } from './talento-info';

describe('TalentoInfo', () => {
  let component: TalentoInfo;
  let fixture: ComponentFixture<TalentoInfo>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TalentoInfo],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(TalentoInfo);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
