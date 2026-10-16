import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CelulaChart } from './celula-chart';

describe('CelulaChart', () => {
  let component: CelulaChart;
  let fixture: ComponentFixture<CelulaChart>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CelulaChart],
    }).compileComponents();

    fixture = TestBed.createComponent(CelulaChart);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
