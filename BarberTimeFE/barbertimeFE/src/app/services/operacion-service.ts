import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { PanelEventoResponse } from '../modelo/panel-evento';

@Injectable({
  providedIn: 'root'
})
export class OperacionService {
  private http = inject(HttpClient);
  private apiUrl = '/api/operaciones';

  obtenerPanel(peluqueriaId: number, fecha: string): Observable<PanelEventoResponse[]> {
    return this.http.get<PanelEventoResponse[]>(`${this.apiUrl}/panel?peluqueriaId=${peluqueriaId}&fecha=${fecha}`);
  }
}