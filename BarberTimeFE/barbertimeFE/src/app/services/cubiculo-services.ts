import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CubiculoRequest, CubiculoResponse } from '../modelo/cubiculo'; // Ajusta la ruta a tu modelo

@Injectable({
  providedIn: 'root'
})
export class CubiculoService {
  private http = inject(HttpClient);
  private apiUrl = '/api/cubiculos';

  // 1. Crear un nuevo cubículo
  crear(cubiculo: CubiculoRequest): Observable<CubiculoResponse> {
    return this.http.post<CubiculoResponse>(this.apiUrl, cubiculo);
  }

  // 2. Obtener un cubículo por su ID
  obtenerPorId(id: number): Observable<CubiculoResponse> {
    return this.http.get<CubiculoResponse>(`${this.apiUrl}/${id}`);
  }

  // 3. Obtener todos los cubículos de una peluquería (Vital para los gestores)
  obtenerPorPeluqueria(peluqueriaId: number): Observable<CubiculoResponse[]> {
    return this.http.get<CubiculoResponse[]>(`${this.apiUrl}/peluqueria/${peluqueriaId}`);
  }

  // 4. Obtener solo los cubículos disponibles de una peluquería
  obtenerDisponibles(peluqueriaId: number): Observable<CubiculoResponse[]> {
    return this.http.get<CubiculoResponse[]>(`${this.apiUrl}/peluqueria/${peluqueriaId}/disponibles`);
  }

  // 5. Cambiar el estado de un cubículo (Usa el PATCH de tu backend)
  cambiarEstado(id: number, nuevoEstado: string): Observable<CubiculoResponse> {
    // Nota: Enviamos el nuevoEstado como un RequestParam (?nuevoEstado=...)
    return this.http.patch<CubiculoResponse>(`${this.apiUrl}/${id}/estado?nuevoEstado=${nuevoEstado}`, {});
  }

  // 6. Eliminar un cubículo
  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}