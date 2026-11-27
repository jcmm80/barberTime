import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

// Interfaces (puedes moverlas a un archivo modelo si prefieres)
export interface LicenciaRequest {
  codigo: string;
  fechaInicio: string;
  fechaFin: string;
  estado: string;
  peluqueriaId: number;
}

export interface LicenciaResponse extends LicenciaRequest {
  id: number;
}

@Injectable({
  providedIn: 'root'
})
export class LicenciaServices {
  private http = inject(HttpClient);
  private apiUrl = '/api/licencias';

  crear(licencia: LicenciaRequest): Observable<LicenciaResponse> {
    return this.http.post<LicenciaResponse>(this.apiUrl, licencia);
  }

  obtenerPorPeluqueria(peluqueriaId: number): Observable<LicenciaResponse[]> {
    return this.http.get<LicenciaResponse[]>(`${this.apiUrl}/peluqueria/${peluqueriaId}`);
  }

  actualizar(id: number, licencia: LicenciaRequest): Observable<LicenciaResponse> {
    return this.http.put<LicenciaResponse>(`${this.apiUrl}/${id}`, licencia);
  }
}