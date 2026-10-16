import { ComponentFixture, TestBed } from '@angular/core/testing';
import { IniciativaChart } from './iniciativa-chart';

describe('IniciativaChart', () => {
  let component: IniciativaChart;
  let fixture: ComponentFixture<IniciativaChart>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [IniciativaChart],
    }).compileComponents();

    fixture = TestBed.createComponent(IniciativaChart);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
