import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { HorarioAtencionRequest, HorarioAtencionResponse } from '../modelo/horario-atencion'; // Ajusta tu ruta

@Injectable({
  providedIn: 'root'
})
export class HorarioAtencionService {
  private http = inject(HttpClient);
  private apiUrl = '/api/horarios';

  crear(horario: HorarioAtencionRequest): Observable<HorarioAtencionResponse> {
    return this.http.post<HorarioAtencionResponse>(this.apiUrl, horario);
  }

  obtenerPorPeluqueria(peluqueriaId: number): Observable<HorarioAtencionResponse[]> {
    return this.http.get<HorarioAtencionResponse[]>(`${this.apiUrl}/peluqueria/${peluqueriaId}`);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
  private handleError(error: HttpErrorResponse) {
    // Si el backend devuelve un mensaje de error en el body
    if (error.error && error.error.message) {
      return throwError(() => new Error(error.error.message));
    }
    // Si el backend devuelve un texto plano
    if (error.error && typeof error.error === 'string') {
      return throwError(() => new Error(error.error));
    }
    // Mensaje por defecto
    return throwError(() => new Error('Ocurrió un error en el servidor. Inténtalo de nuevo.'));
  }
  
}