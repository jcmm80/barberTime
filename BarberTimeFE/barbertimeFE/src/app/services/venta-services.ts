import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';


export interface VentaRequest {
  clienteId: number;
  atencionId: number;
  peluqueriaId: number;
  cajaId: number | null;
  propina_total: number;
  numero_comprobante: string;
  detalles: { productoId: number; cantidad: number }[];
}

@Injectable({
  providedIn: 'root'
})
export class VentaServices {
  private http = inject(HttpClient);
  private apiUrl = `/api/ventas`; // Asumiendo que usas environments

  registrarVenta(request: VentaRequest): Observable<any> {
    return this.http.post(this.apiUrl, request);
  }
}