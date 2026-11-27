import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ProductoServices } from '../../../services/producto-services';
import { CategoriaService } from '../../../services/categoria-service';
import { AuthService } from '../../../services/auth-service';
import { ProductoRequest, ProductoResponse } from '../../../modelo/producto';
import { CategoriaResponse } from '../../../modelo/categoria';

@Component({
  imports: [CommonModule, FormsModule],
  selector: 'app-gestor-productos',
  styleUrl: './gestor-productos.scss',
  templateUrl: './gestor-productos.html',
})
export class GestorProductos implements OnInit {

  private productoService = inject(ProductoServices);
  private categoriaService = inject(CategoriaService);
  private authService = inject(AuthService);

  peluqueriaId = 0;

  categorias = signal<CategoriaResponse[]>([]);
  productos = signal<ProductoResponse[]>([]);
  categoriaSeleccionada = signal<CategoriaResponse | null>(null);

  mostrarFormulario = signal(false);
  cargando = signal(false);
  nuevoProducto = signal<ProductoRequest>({
    nombre: '',
    stock: 0,
    categoriaId: 0,
    peluqueriaId: 0
  });

  ngOnInit(): void {
    this.peluqueriaId = this.authService.getPeluqueriaId();

    if (this.peluqueriaId > 0) {
      this.cargarCategorias();
    } else {
      console.error("No se encontró una peluquería asociada al administrador.");
    }
  }

  private cargarCategorias(): void {
    this.cargando.set(true);
    this.categoriaService.listarPorPeluqueria(this.peluqueriaId).subscribe({
      next: (cats) => {
        this.categorias.set(cats);
        this.cargando.set(false);
        if (cats.length > 0) this.seleccionarCategoria(cats[0]);
      },
      error: (err) => {
        console.error('Error cargando categorías', err);
        this.cargando.set(false);
      }
    });
  }

  seleccionarCategoria(categoria: CategoriaResponse): void {
    this.categoriaSeleccionada.set(categoria);
    this.mostrarFormulario.set(false);
    this.productoService.listarPorCategoria(categoria.id).subscribe({
      next: (prods) => this.productos.set(prods),
      error: (err) => console.error('Error cargando productos', err)
    });
  }

  abrirFormulario(): void {
    const cat = this.categoriaSeleccionada();
    if (!cat) return;

    this.nuevoProducto.set({
      nombre: '',
      stock: 0,
      categoriaId: cat.id,
      peluqueriaId: this.peluqueriaId
    });
    this.mostrarFormulario.set(true);
  }

  cancelarFormulario(): void {
    this.mostrarFormulario.set(false);
  }

  guardarProducto(): void {
    const payload = this.nuevoProducto();
    if (!payload.nombre.trim() || payload.stock < 0) return;

    this.productoService.crear(payload).subscribe({
      next: (prod) => {
        this.productos.update(lista => [...lista, prod]);
        this.mostrarFormulario.set(false);
      },
      error: (err) => console.error('Error creando producto', err)
    });
  }
}