import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Talentos } from './talentos';

describe('Talentos', () => {
  let component: Talentos;
  let fixture: ComponentFixture<Talentos>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Talentos],
    }).compileComponents();

    fixture = TestBed.createComponent(Talentos);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
