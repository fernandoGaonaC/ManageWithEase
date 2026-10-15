import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TalentosFeature } from './talentos';

describe('TalentosFeature', () => {
  let component: TalentosFeature;
  let fixture: ComponentFixture<TalentosFeature>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TalentosFeature],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(TalentosFeature);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
