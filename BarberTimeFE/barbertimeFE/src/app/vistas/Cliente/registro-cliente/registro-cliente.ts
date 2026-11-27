import { Component, OnInit, AfterViewInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router'; // <-- 1. Importamos el Router
import * as L from 'leaflet';
import { ClienteService } from '../../../services/cliente-service';
import { AuthService } from '../../../services/auth-service';
import { ClienteRequest } from '../../../modelo/cliente';

@Component({
  selector: 'app-registro-cliente',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './registro-cliente.html',
  styleUrls: ['./registro-cliente.scss']
})
export class RegistroCliente implements OnInit, AfterViewInit {
  private clienteService = inject(ClienteService);
  private authService = inject(AuthService);
  private cdr = inject(ChangeDetectorRef);
  private router = inject(Router); // <-- 2. Inyectamos el Router

  map!: L.Map;
  marker!: L.Marker;

  nuevoCliente: ClienteRequest = {
    login: '',
    password: '',
    nombre: '',
    apellido: '',
    identificacion: '',
    fechaNacimiento: '',
    email: '',
    telefono: '',
    direccion: '',
    tipoCabello: '',
    latitud: undefined,
    longitud: undefined
  };

  ngOnInit() {
    // Ya no necesitamos buscar el ID de la peluquería
  }

  ngAfterViewInit() {
    this.initMap();
  }

  initMap() {
    const latInicial = 10.3910;
    const lngInicial = -75.4794;
    this.map = L.map('map-registro').setView([latInicial, lngInicial], 13);

    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      attribution: '© OpenStreetMap'
    }).addTo(this.map);

    this.map.on('click', (e: L.LeafletMouseEvent) => {
      const lat = e.latlng.lat;
      const lng = e.latlng.lng;

      if (this.marker) {
        this.map.removeLayer(this.marker);
      }

      this.marker = L.marker([lat, lng]).addTo(this.map);

      this.nuevoCliente.latitud = lat;
      this.nuevoCliente.longitud = lng;

      this.cdr.detectChanges();
    });
  }

  guardarCliente(form: any) {
    if (form.invalid) {
      alert('Por favor, completa todos los campos obligatorios (*).');
      return;
    }

    this.clienteService.crearCliente(this.nuevoCliente).subscribe({
      next: (res) => {
        // 3. Avisamos al usuario y redirigimos
        alert('¡Registro exitoso! Ahora puedes iniciar sesión con tus credenciales.');

        // Limpieza opcional (no estrictamente necesaria si nos vamos a redirigir)
        form.resetForm();
        if (this.marker) {
          this.map.removeLayer(this.marker);
        }

        // 4. Redirigimos a la vista de login
        this.router.navigate(['/iniciar-sesion']);
      },
      error: (err) => {
        console.error(err);
        alert('Error al registrar: ' + (err.error?.message || 'Verifica los datos'));
      }
    });
  }
}