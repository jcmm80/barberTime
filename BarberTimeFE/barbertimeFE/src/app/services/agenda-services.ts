import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AgendaRequest, AgendaResponse } from '../modelo/agenda'; // Ajusta tu ruta

@Injectable({
  providedIn: 'root'
})
export class AgendaService {
  private http = inject(HttpClient);
  private apiUrl = '/api/agendas';

  crear(agenda: AgendaRequest): Observable<AgendaResponse> {
    return this.http.post<AgendaResponse>(this.apiUrl, agenda);
  }

  obtenerPorPeluqueriaYFecha(peluqueriaId: number, fecha: string): Observable<AgendaResponse[]> {
    return this.http.get<AgendaResponse[]>(`${this.apiUrl}/peluqueria/${peluqueriaId}?fecha=${fecha}`);
  }

  // Opcional: si quieres filtrar por un cubículo específico
  obtenerPorCubiculoYFecha(cubiculoId: number, fecha: string): Observable<AgendaResponse[]> {
    return this.http.get<AgendaResponse[]>(`${this.apiUrl}/cubiculo/${cubiculoId}?fecha=${fecha}`);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}