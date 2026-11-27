import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { PeluqueroService } from '../../../services/peluquero-services';
import { AuthService } from '../../../services/auth-service';
import { PeluqueroResponse, PeluqueroRequest } from '../../../modelo/peluquero';

@Component({
  selector: 'app-gestor-peluquero',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './gestor-peluquero.html',
  styleUrls: ['./gestor-peluquero.scss']
})
export class GestorPeluquero implements OnInit {
  private peluqueroService = inject(PeluqueroService);
  private authService = inject(AuthService);
  private cdr = inject(ChangeDetectorRef);

  peluqueros: PeluqueroResponse[] = [];
  peluqueriaId: number = 0;
  
  // Variables para el formulario
  mostrarFormulario: boolean = false;
  esEdicion: boolean = false;
  idPeluqueroEdicion: number | null = null;
  nuevoPeluquero: PeluqueroRequest = this.resetFormulario();

  ngOnInit() {
    const session = this.authService.obtenerUsuarioLocal();
    if (session && session.peluqueriaId) {
      this.peluqueriaId = session.peluqueriaId;
      this.cargarPeluqueros();
    }
  }

  cargarPeluqueros() {
    this.peluqueroService.obtenerPorPeluqueria(this.peluqueriaId).subscribe({
      next: (data) => {
        this.peluqueros = data;
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Error cargando peluqueros', err)
    });
  }

  toggleFormulario() {
    this.mostrarFormulario = !this.mostrarFormulario;
    if (!this.mostrarFormulario) {
      this.resetFormularioYEstado();
    }
  }

  editarPeluquero(peluquero: PeluqueroResponse) {
    this.esEdicion = true;
    this.idPeluqueroEdicion = peluquero.id;
    this.mostrarFormulario = true;
    
    // Mapeamos la respuesta al request para llenar el formulario
    this.nuevoPeluquero = {
      login: peluquero.login,
      password: '', // Dejamos la contraseña en blanco por seguridad
      email: peluquero.email,
      nombre: peluquero.nombre,
      apellido: peluquero.apellido,
      identificacion: peluquero.identificacion,
      telefono: peluquero.telefono,
      especialidad: peluquero.especialidad,
      fechaIngreso: new Date().toISOString().split('T')[0], // Usamos la fecha actual o la de la BD si la tuvieras en el DTO
      peluqueriaId: peluquero.peluqueriaId,
      pcomision: peluquero.pcomision || 0
    };
    
    // Hacemos scroll hacia arriba para ver el formulario
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  guardarPeluquero() {
    this.nuevoPeluquero.peluqueriaId = this.peluqueriaId;

    if (!this.nuevoPeluquero.login) {
      this.nuevoPeluquero.login = this.nuevoPeluquero.email; 
    }

    if (this.esEdicion && this.idPeluqueroEdicion) {
      // ACTUALIZAR
      this.peluqueroService.actualizar(this.idPeluqueroEdicion, this.nuevoPeluquero).subscribe({
        next: () => {
          alert('Peluquero actualizado con éxito');
          this.resetFormularioYEstado();
          this.cargarPeluqueros();
        },
        error: (err) => alert('Error al actualizar: ' + err.message)
      });
    } else {
      // CREAR
      this.peluqueroService.crear(this.nuevoPeluquero).subscribe({
        next: () => {
          alert('Peluquero creado con éxito');
          this.resetFormularioYEstado();
          this.cargarPeluqueros();
        },
        error: (err) => alert('Error al crear: ' + err.message)
      });
    }
  }

  eliminarPeluquero(id: number) {
    if (confirm('¿Estás seguro de eliminar a este peluquero?')) {
      this.peluqueroService.eliminar(id).subscribe({
        next: () => this.cargarPeluqueros(),
        error: (err) => alert('Error al eliminar: ' + err.message)
      });
    }
  }

  private resetFormularioYEstado() {
    this.mostrarFormulario = false;
    this.esEdicion = false;
    this.idPeluqueroEdicion = null;
    this.nuevoPeluquero = this.resetFormulario();
  }

  private resetFormulario(): PeluqueroRequest {
    return {
      login: '',
      password: '',
      email: '',
      nombre: '',
      apellido: '',
      identificacion: '',
      telefono: '',
      especialidad: '',
      fechaIngreso: new Date().toISOString().split('T')[0],
      peluqueriaId: 0,
      pcomision: 0
    };
  }
}