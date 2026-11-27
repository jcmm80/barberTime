import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { PrestamoRequest, PrestamoResponse } from '../modelo/prestamo'; // Ajusta la ruta según tu carpeta

@Injectable({
    providedIn: 'root'
})
export class PrestamoService {
    private http = inject(HttpClient);
    private apiUrl = '/api/prestamos';

    crearPrestamo(request: PrestamoRequest): Observable<PrestamoResponse> {
        return this.http.post<PrestamoResponse>(this.apiUrl, request);
    }

    obtenerPorPeluquero(empleadoId: number): Observable<PrestamoResponse[]> {
        return this.http.get<PrestamoResponse[]>(`${this.apiUrl}/peluquero/${empleadoId}`);
    }

    anularPrestamo(id: number): Observable<PrestamoResponse> {
        return this.http.put<PrestamoResponse>(`${this.apiUrl}/${id}/anular`, {});
    }
    
    obtenerTodos(): Observable<PrestamoResponse[]> {
        return this.http.get<PrestamoResponse[]>(this.apiUrl);
    }

    aprobarPrestamo(id: number): Observable<PrestamoResponse> {
        return this.http.put<PrestamoResponse>(`${this.apiUrl}/${id}/aprobar`, {});
    }

    rechazarPrestamo(id: number): Observable<PrestamoResponse> {
        return this.http.put<PrestamoResponse>(`${this.apiUrl}/${id}/rechazar`, {});
    }
}