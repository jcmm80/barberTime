import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AbonoRequest, AbonoResponse } from '../modelo/abono'; // Ajusta tu ruta

@Injectable({
  providedIn: 'root'
})
export class AbonoServices {
  private http = inject(HttpClient);
  private apiUrl = '/api/abonos';

  registrarAbono(request: AbonoRequest): Observable<AbonoResponse> {
    return this.http.post<AbonoResponse>(this.apiUrl, request);
  }

  obtenerPorPrestamo(prestamoId: number): Observable<AbonoResponse[]> {
    return this.http.get<AbonoResponse[]>(`${this.apiUrl}/prestamo/${prestamoId}`);
  }
}