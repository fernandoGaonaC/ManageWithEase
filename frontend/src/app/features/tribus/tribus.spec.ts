import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Tribus } from './tribus';

describe('Tribus', () => {
  let component: Tribus;
  let fixture: ComponentFixture<Tribus>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Tribus],
    }).compileComponents();

    fixture = TestBed.createComponent(Tribus);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
