import { ComponentFixture, TestBed } from '@angular/core/testing';
import { GestorProducto } from './gestor-producto';

describe('GestorProducto', () => {
  let component: GestorProducto;
  let fixture: ComponentFixture<GestorProducto>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GestorProducto],
    }).compileComponents();

    fixture = TestBed.createComponent(GestorProducto);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
