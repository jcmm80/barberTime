import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser';
import { HttpErrorResponse } from '@angular/common/http';
import { ClienteService } from '../../../services/cliente-service'; 
import { AuthService } from '../../../services/auth-service'; 

@Component({
  selector: 'app-perfil-cliente',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './perfil-cliente.html',
  styleUrls: ['./perfil-cliente.scss']
})
export class PerfilCliente implements OnInit {
  private fb = inject(FormBuilder);
  private clienteService = inject(ClienteService);
  private authService = inject(AuthService);
  private sanitizer = inject(DomSanitizer);
  private cdr = inject(ChangeDetectorRef);

  clienteId: number = 0;
  perfilForm!: FormGroup;
  
  cargando: boolean = true;
  guardando: boolean = false;
  mensajeExito: string = '';
  mensajeError: string = '';
  
  mapaUrl: SafeResourceUrl | null = null;

  ngOnInit() {
    this.inicializarFormulario();
    this.cargarDatosCliente();
  }

  inicializarFormulario() {
    this.perfilForm = this.fb.group({
      // 🔥 Ahora todos son editables
      login: ['', Validators.required],
      password: [''], // Opcional (solo si quiere cambiarla)
      nombre: ['', Validators.required],
      apellido: ['', Validators.required],
      identificacion: ['', Validators.required], // 🔥 Ya no está deshabilitado
      fechaNacimiento: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      telefono: ['', Validators.required],
      direccion: ['', Validators.required],
      tipoCabello: [''],
      latitud: [null],
      longitud: [null]
    });

    this.perfilForm.get('latitud')?.valueChanges.subscribe(() => this.actualizarMapa());
    this.perfilForm.get('longitud')?.valueChanges.subscribe(() => this.actualizarMapa());
  }

  cargarDatosCliente() {
    const session = this.authService.obtenerUsuarioLocal();
    if (session && session.id) {
      this.clienteId = session.id;
      
      this.clienteService.obtenerPorId(this.clienteId).subscribe({
        next: (data) => {
          this.perfilForm.patchValue({
            login: data.login, // 🔥 Cargamos el login
            nombre: data.nombre,
            apellido: data.apellido,
            identificacion: data.identificacion,
            fechaNacimiento: data.fechaNacimiento,
            email: data.email,
            telefono: data.telefono,
            direccion: data.direccion,
            tipoCabello: data.tipoCabello,
            latitud: data.latitud,
            longitud: data.longitud
          });
          
          this.cargando = false;
          this.cdr.detectChanges();
        },
        error: (err: HttpErrorResponse) => {
          this.mensajeError = 'Error al cargar los datos del perfil.';
          this.cargando = false;
          this.cdr.detectChanges();
        }
      });
    }
  }

  obtenerUbicacionActual() {
    if (navigator.geolocation) {
      navigator.geolocation.getCurrentPosition(
        (position) => {
          this.perfilForm.patchValue({
            latitud: position.coords.latitude,
            longitud: position.coords.longitude
          });
        },
        (error) => {
          alert('No se pudo obtener la ubicación. Verifica los permisos de tu navegador.');
        }
      );
    } else {
      alert('Tu navegador no soporta geolocalización.');
    }
  }

  actualizarMapa() {
    const lat = this.perfilForm.get('latitud')?.value;
    const lng = this.perfilForm.get('longitud')?.value;

    if (lat && lng) {
      const bbox = `${lng - 0.005}%2C${lat - 0.005}%2C${lng + 0.005}%2C${lat + 0.005}`;
      const url = `https://www.openstreetmap.org/export/embed.html?bbox=${bbox}&layer=mapnik&marker=${lat}%2C${lng}`;
      this.mapaUrl = this.sanitizer.bypassSecurityTrustResourceUrl(url);
    }
  }

  guardarCambios() {
    if (this.perfilForm.invalid) {
      this.perfilForm.markAllAsTouched();
      return;
    }

    this.guardando = true;
    this.mensajeExito = '';
    this.mensajeError = '';

    // Obtenemos todos los valores
    const request = this.perfilForm.getRawValue();

    // 🔥 Lógica para no sobreescribir la contraseña si se deja en blanco
    if (!request.password || request.password.trim() === '') {
      delete request.password; 
    }

    this.clienteService.actualizar(this.clienteId, request).subscribe({
      next: () => {
        this.mensajeExito = 'Perfil actualizado correctamente.';
        this.guardando = false;
        this.perfilForm.get('password')?.reset(); // Limpiamos el campo de contraseña
        this.cdr.detectChanges();
      },
      error: (err: HttpErrorResponse) => {
        this.mensajeError = err.error?.message || 'Error al actualizar el perfil.';
        this.guardando = false;
        this.cdr.detectChanges();
      }
    });
  }
}