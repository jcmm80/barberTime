import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { PeluqueroResponse, PeluqueroRequest } from '../modelo/peluquero';

@Injectable({
  providedIn: 'root'
})
export class PeluqueroService {
  private http = inject(HttpClient);
  private apiUrl = '/api/peluqueros'; 

  // 1. Crear un nuevo peluquero
  crear(peluquero: PeluqueroRequest): Observable<PeluqueroResponse> {
    return this.http.post<PeluqueroResponse>(this.apiUrl, peluquero);
  }

  // 2. Obtener todos los peluqueros de una sede
  obtenerPorPeluqueria(peluqueriaId: number): Observable<PeluqueroResponse[]> {
    return this.http.get<PeluqueroResponse[]>(`${this.apiUrl}/peluqueria/${peluqueriaId}`);
  }

  // 3. Obtener datos de un peluquero por ID (útil para el perfil y la sesión)
  obtenerPorId(id: number): Observable<PeluqueroResponse> {
    return this.http.get<PeluqueroResponse>(`${this.apiUrl}/${id}`);
  }

  // 4. Actualizar datos (para la vista de Mi Perfil)
  actualizar(id: number, peluquero: PeluqueroRequest): Observable<PeluqueroResponse> {
    return this.http.put<PeluqueroResponse>(`${this.apiUrl}/${id}`, peluquero);
  }

  // 5. Eliminar un peluquero (NUEVO)
  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  // Manejo de errores estandarizado
  private handleError(error: HttpErrorResponse) {
    if (error.error && error.error.message) {
      return throwError(() => new Error(error.error.message));
    }
    if (error.error && typeof error.error === 'string') {
      return throwError(() => new Error(error.error));
    }
    return throwError(() => new Error('Ocurrió un error en el servidor. Inténtalo de nuevo.'));
  }
}