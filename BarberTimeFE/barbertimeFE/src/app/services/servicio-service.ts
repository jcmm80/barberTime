import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ServicioResponse } from '../modelo/servicio';

@Injectable({
  providedIn: 'root'
})
export class ServicioService {
  private http = inject(HttpClient);
  private apiUrl = '/api/servicios'; // Ajusta a tu ruta real

  obtenerPorPeluqueria(peluqueriaId: number): Observable<ServicioResponse[]> {
    return this.http.get<ServicioResponse[]>(`${this.apiUrl}/peluqueria/${peluqueriaId}`);
  }
}