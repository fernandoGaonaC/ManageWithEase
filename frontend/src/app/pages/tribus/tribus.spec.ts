import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { Tribus } from './tribus';

describe('TribusPage', () => {
  let component: Tribus;
  let fixture: ComponentFixture<Tribus>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Tribus],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(Tribus);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
