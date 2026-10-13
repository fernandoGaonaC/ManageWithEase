import { TestBed } from '@angular/core/testing';
import { TribuApi } from './tribu-api';

describe('TribuApi', () => {
  let service: TribuApi;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(TribuApi);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
