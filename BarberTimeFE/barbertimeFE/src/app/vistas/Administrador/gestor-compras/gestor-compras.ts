import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CompraServices } from '../../../services/compra-services';
import { ProveedorServices } from '../../../services/proveedor-services';
import { CategoriaService } from '../../../services/categoria-service';
import { ProductoServices } from '../../../services/producto-services';
import { AuthService } from '../../../services/auth-service';
import { DetalleItemCarrito, CompraRequest } from '../../../modelo/compra';

@Component({
  selector: 'app-gestor-compras',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './gestor-compras.html',
  styleUrl: './gestor-compras.scss',
})
export class GestorCompras implements OnInit {
  private compraService = inject(CompraServices);
  private proveedorService = inject(ProveedorServices);
  private categoriaService = inject(CategoriaService);
  private productoService = inject(ProductoServices);
  private authService = inject(AuthService);

  peluqueriaId = 0;

  // Listas para los selectores
  proveedores = signal<any[]>([]);
  categorias = signal<any[]>([]);
  productos = signal<any[]>([]);

  // Selecciones del usuario
  proveedorSeleccionado = signal<number | null>(null);
  categoriaSeleccionada = signal<number | null>(null);
  
  // Item temporal para agregar
  productoSeleccionado = signal<number | null>(null);
  cantidadItem = signal<number>(1);
  precioCompraItem = signal<number>(0);

  // Carrito
  carrito = signal<DetalleItemCarrito[]>([]);
  totalCompra = signal<number>(0);

  ngOnInit(): void {
    this.peluqueriaId = this.authService.getPeluqueriaId();
    this.cargarProveedores();
    this.cargarCategorias();
  }

  cargarProveedores(): void {
    this.proveedorService.listarPorPeluqueria(this.peluqueriaId).subscribe({
      next: (data) => this.proveedores.set(data)
    });
  }

  cargarCategorias(): void {
    this.categoriaService.listarPorPeluqueria(this.peluqueriaId).subscribe({
      next: (data) => this.categorias.set(data)
    });
  }

  onCategoriaChange(): void {
    const catId = this.categoriaSeleccionada();
    this.productos.set([]);
    this.productoSeleccionado.set(null);

    if (catId) {
      this.productoService.listarPorCategoria(catId).subscribe({
        next: (data) => this.productos.set(data)
      });
    }
  }

    agregarAlCarrito(): void {
    const prodId = this.productoSeleccionado();
    const cant = this.cantidadItem();
    const precio = this.precioCompraItem();

    if (!prodId || cant <= 0 || precio <= 0) {
      alert('Seleccione un producto, una cantidad mayor a 0 y un precio válido.');
      return;
    }

    const productoObj = this.productos().find(p => p.id === prodId);
    
    // 👇 NUEVA VALIDACIÓN DE SEGURIDAD 👇
    if (!productoObj) {
      alert('Error: No se encontró la información del producto seleccionado.');
      return;
    }

    // Verificar si ya está en el carrito
    const existeIndex = this.carrito().findIndex(item => item.productoId === prodId);
    
    if (existeIndex >= 0) {
      // Actualizar cantidad y precio
      this.carrito.update(items => {
        const nuevos = [...items];
        nuevos[existeIndex].cantidad += cant;
        nuevos[existeIndex].precioCompra = precio;
        return nuevos;
      });
    } else {
      // Agregar nuevo
      this.carrito.update(items => [
        ...items,
        {
          productoId: prodId,
          productoNombre: productoObj.nombre, // Ahora es seguro acceder aquí
          cantidad: cant,
          precioCompra: precio
        }
      ]);
    }

    this.calcularTotal();
    
    // Resetear inputs de item
    this.productoSeleccionado.set(null);
    this.cantidadItem.set(1);
    this.precioCompraItem.set(0);
  }

  removerDelCarrito(index: number): void {
    this.carrito.update(items => items.filter((_, i) => i !== index));
    this.calcularTotal();
  }

  calcularTotal(): void {
    const total = this.carrito().reduce((acc, item) => acc + (item.cantidad * item.precioCompra), 0);
    this.totalCompra.set(total);
  }

  guardarCompra(): void {
    const provId = this.proveedorSeleccionado();
    const items = this.carrito();

    if (!provId || items.length === 0) {
      alert('Debe seleccionar un proveedor y agregar al menos un producto.');
      return;
    }

    const payload: CompraRequest = {
      proveedorId: provId,
      peluqueriaId: this.peluqueriaId,
      fecha_compra: new Date().toISOString(),
      estado_pago: 'PAGADO',
      detalles: items.map(i => ({
        productoId: i.productoId,
        cantidad: i.cantidad,
        precioCompra: i.precioCompra
      }))
    };

    this.compraService.registrarCompra(payload).subscribe({
      next: () => {
        alert('¡Compra registrada y stock actualizado con éxito!');
        this.carrito.set([]);
        this.totalCompra.set(0);
        this.proveedorSeleccionado.set(null);
      },
      error: (err) => alert('Error al registrar la compra: ' + err.error?.message)
    });
  }
}