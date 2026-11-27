import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AdministradorRequest, AdministradorResponse } from '../modelo/administrador';

@Injectable({
  providedIn: 'root'
})
export class AdministradorService {
  private http = inject(HttpClient);
  private apiUrl = '/api/administradores';

  crear(administrador: AdministradorRequest): Observable<AdministradorResponse> {
    return this.http.post<AdministradorResponse>(this.apiUrl, administrador);
  }

  obtenerPorPeluqueria(peluqueriaId: number): Observable<AdministradorResponse[]> {
    return this.http.get<AdministradorResponse[]>(`${this.apiUrl}/peluqueria/${peluqueriaId}`);
  }
  
  obtenerPorId(id: number): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/${id}`);
  }

  actualizar(id: number, admin: any): Observable<any> {
    return this.http.put(`${this.apiUrl}/${id}`, admin);
  }
}