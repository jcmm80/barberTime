import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ProveedorServices } from '../../../services/proveedor-services';
import { AuthService } from '../../../services/auth-service';
import { ProveedorRequest, ProveedorResponse } from '../../../modelo/proveedor';

@Component({
  selector: 'app-gestor-proveedor',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './gestor-proveedor.html',
  styleUrl: './gestor-proveedor.scss',
})
export class GestorProveedor implements OnInit {
  private proveedorService = inject(ProveedorServices);
  private authService = inject(AuthService);

  peluqueriaId = 0;
  proveedores = signal<ProveedorResponse[]>([]);
  
  mostrarFormulario = signal(false);
  proveedorEditando = signal<ProveedorResponse | null>(null);

  nuevoProveedor = signal<ProveedorRequest>({
    nombre: '',
    nit_documento: '',
    contacto_nombre: '',
    estado: 'Activo',
    peluqueriaId: 0
  });

  ngOnInit(): void {
    this.peluqueriaId = this.authService.getPeluqueriaId();
    if (this.peluqueriaId > 0) {
      this.cargarProveedores();
    }
  }

  cargarProveedores(): void {
    this.proveedorService.listarPorPeluqueria(this.peluqueriaId).subscribe({
      next: (data) => this.proveedores.set(data),
      error: (err) => console.error('Error cargando proveedores', err)
    });
  }

  abrirFormularioCrear(): void {
    this.proveedorEditando.set(null);
    this.nuevoProveedor.set({
      nombre: '',
      nit_documento: '',
      contacto_nombre: '',
      estado: 'Activo',
      peluqueriaId: this.peluqueriaId
    });
    this.mostrarFormulario.set(true);
  }

  abrirFormularioEditar(prov: ProveedorResponse): void {
    this.proveedorEditando.set(prov);
    this.nuevoProveedor.set({
      nombre: prov.nombre,
      nit_documento: prov.nit_documento,
      contacto_nombre: prov.contacto_nombre,
      estado: prov.estado,
      peluqueriaId: prov.peluqueriaId
    });
    this.mostrarFormulario.set(true);
  }

  cancelarFormulario(): void {
    this.mostrarFormulario.set(false);
  }

  guardarProveedor(): void {
    const payload = this.nuevoProveedor();
    if (!payload.nombre.trim() || !payload.nit_documento.trim()) return;

    if (this.proveedorEditando()) {
      // Actualizar
      this.proveedorService.actualizar(this.proveedorEditando()!.id, payload).subscribe({
        next: (provActualizado) => {
          this.proveedores.update(lista => 
            lista.map(p => p.id === provActualizado.id ? provActualizado : p)
          );
          this.mostrarFormulario.set(false);
        },
        error: () => alert('Error al actualizar el proveedor')
      });
    } else {
      // Crear
      this.proveedorService.crear(payload).subscribe({
        next: (nuevo) => {
          this.proveedores.update(lista => [...lista, nuevo]);
          this.mostrarFormulario.set(false);
        },
        error: () => alert('Error al crear el proveedor')
      });
    }
  }

  eliminarProveedor(prov: ProveedorResponse): void {
    const confirmado = confirm(`¿Estás seguro de eliminar al proveedor "${prov.nombre}"?`);
    if (!confirmado) return;

    this.proveedorService.eliminar(prov.id).subscribe({
      next: () => {
        this.proveedores.update(lista => lista.filter(p => p.id !== prov.id));
      },
      error: () => {
        alert('No se puede eliminar el proveedor porque tiene compras registradas.');
      }
    });
  }
}