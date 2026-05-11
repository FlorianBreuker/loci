import { ComponentFixture, TestBed } from '@angular/core/testing';

import { LoadingFullComponent } from './loading-full.component';

describe('LoadingFullComponent', () => {
  let component: LoadingFullComponent;
  let fixture: ComponentFixture<LoadingFullComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LoadingFullComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(LoadingFullComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
