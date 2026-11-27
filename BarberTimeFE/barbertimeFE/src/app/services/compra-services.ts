import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CompraRequest } from '../modelo/compra';

@Injectable({ providedIn: 'root' })
export class CompraServices {
  private http = inject(HttpClient);
  private readonly apiUrl = '/api/compras';

  registrarCompra(payload: CompraRequest): Observable<any> {
    return this.http.post(this.apiUrl, payload);
  }
}