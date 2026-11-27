import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpParams } from '@angular/common/http';
import { Observable, catchError, throwError } from 'rxjs';
import { CategoriaRequest, CategoriaResponse } from '../modelo/categoria';

@Injectable({
  providedIn: 'root'
})
export class CategoriaService {
  private http = inject(HttpClient);
  private apiUrl = 'api/categorias'; // Ajusta el puerto si es necesario

  // AHORA RECIBE EL ID DE LA PELUQUERÍA PARA FILTRAR DESDE EL BACKEND
  getCategorias(peluqueriaId: number): Observable<CategoriaResponse[]> {
    const params = new HttpParams().set('peluqueriaId', peluqueriaId.toString());
    return this.http.get<CategoriaResponse[]>(this.apiUrl, { params });
  }

  crearCategoria(categoria: CategoriaRequest): Observable<CategoriaResponse> {
    return this.http.post<CategoriaResponse>(this.apiUrl, categoria);
  }

  actualizarCategoria(id: number, categoria: CategoriaRequest): Observable<CategoriaResponse> {
    return this.http.put<CategoriaResponse>(`${this.apiUrl}/${id}`, categoria);
  }

  eliminarCategoria(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`).pipe(
      catchError((error: HttpErrorResponse) => {
        // Si el backend lanza error porque hay productos asociados (Foreign Key)
        if (error.status === 500 || error.status === 400) {
          return throwError(() => new Error('No se puede eliminar la categoría porque tiene productos asociados.'));
        }
        return throwError(() => new Error('Error al eliminar la categoría.'));
      })
    );
  }
    listarPorPeluqueria(peluqueriaId: number): Observable<CategoriaResponse[]> {
    return this.http.get<CategoriaResponse[]>(`${this.apiUrl}?peluqueriaId=${peluqueriaId}`);
  }
}