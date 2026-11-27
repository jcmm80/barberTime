import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ProductoRequest, ProductoResponse } from '../modelo/producto';

@Injectable({ providedIn: 'root' })
export class ProductoServices {

  private http = inject(HttpClient);
  private readonly apiUrl = 'api/productos';

  listarPorCategoria(categoriaId: number): Observable<ProductoResponse[]> {
    return this.http.get<ProductoResponse[]>(`${this.apiUrl}?categoriaId=${categoriaId}`);
  }

  listarPorPeluqueria(peluqueriaId: number): Observable<ProductoResponse[]> {
    return this.http.get<ProductoResponse[]>(`${this.apiUrl}?peluqueriaId=${peluqueriaId}`);
  }

  crear(payload: ProductoRequest): Observable<ProductoResponse> {
    return this.http.post<ProductoResponse>(this.apiUrl, payload);
  }
}