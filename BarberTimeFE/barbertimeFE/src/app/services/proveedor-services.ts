import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ProveedorRequest, ProveedorResponse } from '../modelo/proveedor'; // Ajusta la ruta

@Injectable({ providedIn: 'root' })
export class ProveedorServices {
  private http = inject(HttpClient);
  private readonly apiUrl = '/api/proveedores'; // Usa ruta relativa por el proxy

  listarPorPeluqueria(peluqueriaId: number): Observable<ProveedorResponse[]> {
    return this.http.get<ProveedorResponse[]>(`${this.apiUrl}?peluqueriaId=${peluqueriaId}`);
  }

  crear(payload: ProveedorRequest): Observable<ProveedorResponse> {
    return this.http.post<ProveedorResponse>(this.apiUrl, payload);
  }

  actualizar(id: number, payload: ProveedorRequest): Observable<ProveedorResponse> {
    return this.http.put<ProveedorResponse>(`${this.apiUrl}/${id}`, payload);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}