import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Tribus_feature } from './tribus_feature';

describe('Tribus', () => {
  let component: Tribus_feature;
  let fixture: ComponentFixture<Tribus_feature>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Tribus_feature],
    }).compileComponents();

    fixture = TestBed.createComponent(Tribus_feature);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
