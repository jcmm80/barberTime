import { Component, OnInit, AfterViewInit, inject, ElementRef, ViewChild, NgZone, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import * as L from 'leaflet';
import { PeluqueriaService } from '../../../services/peluqueria-services';
import { PeluqueriaRequest, PeluqueriaResponse } from '../../../modelo/peluqueria';

@Component({
  selector: 'app-gestor-peluqueria',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './gestor-peluqueria.html',
  styleUrls: ['./gestor-peluqueria.scss']
})
export class GestorPeluqueria implements OnInit, AfterViewInit {
  private peluqueriaService = inject(PeluqueriaService);
  private ngZone = inject(NgZone); 
  private cdr = inject(ChangeDetectorRef); // Inyectamos ChangeDetectorRef

  @ViewChild('mapContainer') mapContainer!: ElementRef;
  private map!: L.Map;
  private marker!: L.Marker;

  peluquerias: PeluqueriaResponse[] = [];
  nuevaPeluqueria: PeluqueriaRequest = this.limpiarFormulario();

  mensajeExito: string = '';
  mensajeError: string = '';

  ngOnInit(): void {
    this.cargarPeluquerias();
  }

  ngAfterViewInit(): void {
    this.inicializarMapa();
  }

  cargarPeluquerias() {
    this.peluqueriaService.obtenerTodas().subscribe({
      next: (data) => {
        // Envolvemos la asignación en NgZone para asegurar que Angular 
        // se entere si venimos de un contexto externo
        this.ngZone.run(() => {
          this.peluquerias = data;
          this.cdr.detectChanges(); // Forzamos la actualización de la vista
        });
      },
      error: (err) => console.error(err)
    });
  }

  inicializarMapa() {
    const iconDefault = new L.Icon({
      iconRetinaUrl: 'assets/leaflet/marker-icon-2x.png',
      iconUrl: 'assets/leaflet/marker-icon.png',
      shadowUrl: 'assets/leaflet/marker-shadow.png',
      iconSize: [25, 41],
      iconAnchor: [12, 41],
      popupAnchor: [1, -34],
      tooltipAnchor: [16, -28],
      shadowSize: [41, 41]
    });
    L.Marker.mergeOptions({ icon: iconDefault });

    // Coordenadas iniciales de Cartagena
    const latInicial = 10.3910;
    const lngInicial = -75.4794;

    this.map = L.map(this.mapContainer.nativeElement).setView([latInicial, lngInicial], 13);

    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      attribution: '© OpenStreetMap contributors'
    }).addTo(this.map);

    // Evento de clic en el mapa envuelto en NgZone
    this.map.on('click', (e: L.LeafletMouseEvent) => {
      this.ngZone.run(() => {
        const { lat, lng } = e.latlng;

        this.nuevaPeluqueria.latitud = lat;
        this.nuevaPeluqueria.longitud = lng;

        if (this.marker) {
          this.map.removeLayer(this.marker);
        }
        this.marker = L.marker([lat, lng]).addTo(this.map);
        this.marker.bindPopup(`Lat: ${lat.toFixed(4)}, Lng: ${lng.toFixed(4)}`).openPopup();
        
        // Forzamos la detección de cambios para que desaparezca el mensaje amarillo
        this.cdr.detectChanges(); 
      });
    });
  }

  guardarPeluqueria() {
    this.mensajeError = '';

    // 1. Validar campos de texto
    if (!this.nuevaPeluqueria.nombre.trim() ||
      !this.nuevaPeluqueria.razonSocial.trim() ||
      !this.nuevaPeluqueria.correo.trim() ||
      !this.nuevaPeluqueria.telefono.trim() ||
      !this.nuevaPeluqueria.ciudad.trim() ||
      !this.nuevaPeluqueria.barrio.trim() ||
      !this.nuevaPeluqueria.fechaApertura) {
      this.mensajeError = "Por favor, completa todos los campos obligatorios.";
      return;
    }

    // 2. Validar ubicación (usando el marcador, es más seguro que comparar con 0)
    if (!this.marker) {
      this.mensajeError = "Por favor, selecciona la ubicación de la peluquería haciendo clic en el mapa.";
      return;
    }

    // 3. Validar correo
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(this.nuevaPeluqueria.correo)) {
      this.mensajeError = "Por favor, ingresa un correo electrónico válido.";
      return;
    }

    // 4. Enviar al backend
    this.peluqueriaService.crear(this.nuevaPeluqueria).subscribe({
      next: (res) => {
        this.mensajeExito = 'Peluquería creada exitosamente.';
        this.mensajeError = '';
        
        // Limpiamos el formulario y el marcador
        this.nuevaPeluqueria = this.limpiarFormulario();
        if (this.marker) {
          this.map.removeLayer(this.marker);
          // @ts-ignore (Para evitar error de TypeScript al borrar el marcador)
          this.marker = undefined; 
        }

        // Recargamos la tabla
        this.cargarPeluquerias(); 
        
        setTimeout(() => this.mensajeExito = '', 3000);
      },
      error: (err) => {
        this.mensajeError = 'Error al crear: ' + (err.error?.error || err.error?.message || 'Servidor no disponible');
      }
    });
  }

  private limpiarFormulario(): PeluqueriaRequest {
    return {
      nombre: '',
      latitud: 0, 
      longitud: 0, 
      fechaApertura: new Date().toISOString().split('T')[0],
      razonSocial: '',
      telefono: '',
      correo: '',
      ciudad: '',
      barrio: '',
      horarioApertura: '08:00',
      horarioCierre: '18:00',
      cantidadCubiculos: 1
    };
  }
}