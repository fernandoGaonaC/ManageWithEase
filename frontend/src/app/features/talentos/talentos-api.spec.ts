import { TestBed } from '@angular/core/testing';
import { TalentosApi } from './talentos-api';

describe('TalentosApi', () => {
  let service: TalentosApi;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(TalentosApi);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
