import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Celulas } from './celulas';

describe('Celulas', () => {
  let component: Celulas;
  let fixture: ComponentFixture<Celulas>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Celulas],
    }).compileComponents();

    fixture = TestBed.createComponent(Celulas);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
