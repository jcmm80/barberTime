import { Component, OnInit, inject, ChangeDetectorRef, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { CategoriaService } from '../../../services/categoria-service';
import { CategoriaResponse } from '../../../modelo/categoria';

@Component({
  selector: 'app-gestor-categorias',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './gestor-categorias.html',
  styleUrl: './gestor-categorias.scss',
  changeDetection: ChangeDetectionStrategy.OnPush 
})
export class GestorCategorias implements OnInit {
  private categoriaService = inject(CategoriaService);
  private fb = inject(FormBuilder);
  private cdr = inject(ChangeDetectorRef);

  // Estado del componente
  categorias: CategoriaResponse[] = [];
  categoriaForm: FormGroup;
  editando: boolean = false;
  idCategoriaEditando: number | null = null;
  
  // ID de la peluquería logueada
  peluqueriaIdLogueada!: number; 

  mensajeExito: string = '';
  mensajeError: string = '';

  constructor() {
    this.categoriaForm = this.fb.group({
      descripcion: ['', [Validators.required, Validators.minLength(3)]]
    });
  }

// gestor-categorias.ts

  ngOnInit(): void {
    // 1. Obtenemos el objeto usuario del localStorage
    const userStr = localStorage.getItem('usuario');
    
    if (userStr) {
      const usuario = JSON.parse(userStr);
      this.peluqueriaIdLogueada = usuario.peluqueriaId;

      // 2. Validación: Si el usuario no tiene peluquería (ej. es Super)
      if (!this.peluqueriaIdLogueada) {
        this.mostrarError('Este usuario no está asignado a ninguna peluquería.');
        return; // Detenemos la ejecución
      }
      
      // 3. Si todo está bien, cargamos las categorías de ESA peluquería
      this.cargarCategorias();
    } else {
      this.mostrarError('No hay sesión activa.');
    }
  }

  cargarCategorias() {
    // AHORA LE PASAMOS EL ID AL SERVICIO
    this.categoriaService.getCategorias(this.peluqueriaIdLogueada).subscribe({
      next: (data) => {
        // YA NO HACEMOS FILTER AQUÍ, EL BACKEND YA NOS TRAE SOLO LAS CORRECTAS
        this.categorias = data; 
        this.cdr.detectChanges(); 
      },
      error: (err) => {
        this.mostrarError('Error al cargar las categorías.');
      }
    });
  }

  guardarCategoria() {
    if (this.categoriaForm.invalid) {
      this.categoriaForm.markAllAsTouched();
      return;
    }

    const request = {
      descripcion: this.categoriaForm.value.descripcion,
      peluqueriaId: this.peluqueriaIdLogueada
    };

    if (this.editando && this.idCategoriaEditando) {
      // Actualizar
      this.categoriaService.actualizarCategoria(this.idCategoriaEditando, request).subscribe({
        next: () => {
          this.mostrarExito('Categoría actualizada correctamente.');
          this.cancelarEdicion();
          this.cargarCategorias();
        },
        error: () => this.mostrarError('Error al actualizar la categoría.')
      });
    } else {
      // Crear nueva
      this.categoriaService.crearCategoria(request).subscribe({
        next: () => {
          this.mostrarExito('Categoría creada correctamente.');
          this.categoriaForm.reset(); 
          this.cargarCategorias();
        },
        error: () => this.mostrarError('Error al crear la categoría.')
      });
    }
  }

  editarCategoria(categoria: CategoriaResponse) {
    this.editando = true;
    this.idCategoriaEditando = categoria.id;
    this.categoriaForm.patchValue({
      descripcion: categoria.descripcion
    });
    this.cdr.detectChanges();
  }

  cancelarEdicion() {
    this.editando = false;
    this.idCategoriaEditando = null;
    this.categoriaForm.reset();
    this.cdr.detectChanges();
  }

  eliminarCategoria(id: number) {
    if (confirm('¿Estás seguro de eliminar esta categoría?')) {
      this.categoriaService.eliminarCategoria(id).subscribe({
        next: () => {
          this.mostrarExito('Categoría eliminada correctamente.');
          this.cargarCategorias();
        },
        error: (err) => {
          this.mostrarError(err.message || 'Error al eliminar la categoría.');
        }
      });
    }
  }

  mostrarExito(msg: string) {
    this.mensajeExito = msg;
    this.mensajeError = '';
    this.cdr.detectChanges(); 
    setTimeout(() => {
      this.mensajeExito = '';
      this.cdr.detectChanges(); 
    }, 3000);
  }

  mostrarError(msg: string) {
    this.mensajeError = msg;
    this.mensajeExito = '';
    this.cdr.detectChanges(); 
    setTimeout(() => {
      this.mensajeError = '';
      this.cdr.detectChanges(); 
    }, 4000);
  }
}