import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { Talentos } from './talentos';

describe('TalentosPage', () => {
  let component: Talentos;
  let fixture: ComponentFixture<Talentos>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Talentos],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(Talentos);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
