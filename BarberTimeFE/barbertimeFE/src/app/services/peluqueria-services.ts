import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { PeluqueriaRequest, PeluqueriaResponse } from '../modelo/peluqueria';

@Injectable({
  providedIn: 'root'
})
export class PeluqueriaService {

  // Inyectamos HttpClient usando la nueva función inject() de Angular 17+
  private http = inject(HttpClient);
  
  // URL base del backend. Recuerda verificar el puerto de tu Spring Boot.
  private apiUrl = '/api/peluquerias';

  // 1. Obtener todas las peluquerías (Para la tabla)
  obtenerTodas(): Observable<PeluqueriaResponse[]> {
    return this.http.get<PeluqueriaResponse[]>(this.apiUrl);
  }

  // 2. Obtener una peluquería por ID (Para editar o ver detalle)
  obtenerPorId(id: number): Observable<PeluqueriaResponse> {
    return this.http.get<PeluqueriaResponse>(`${this.apiUrl}/${id}`);
  }

  // 3. Crear una nueva peluquería
  crear(peluqueria: PeluqueriaRequest): Observable<PeluqueriaResponse> {
    return this.http.post<PeluqueriaResponse>(this.apiUrl, peluqueria);
  }

  // 4. Actualizar una peluquería existente
  actualizar(id: number, peluqueria: PeluqueriaRequest): Observable<PeluqueriaResponse> {
    return this.http.put<PeluqueriaResponse>(`${this.apiUrl}/${id}`, peluqueria);
  }

  // 5. Eliminar una peluquería
  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  // 6. (Opcional) Buscar por ciudad, útil si tienes un buscador en la tabla
  buscarPorCiudad(ciudad: string): Observable<PeluqueriaResponse[]> {
    return this.http.get<PeluqueriaResponse[]>(`${this.apiUrl}?ciudad=${ciudad}`);
  }
}