import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { AtencionRequest, AtencionResponse } from '../modelo/atencion';

@Injectable({
  providedIn: 'root'
})
export class AtencionService {
  private http = inject(HttpClient);
  private apiUrl = '/api/atenciones';

  crearAtencion(request: AtencionRequest): Observable<AtencionResponse> {
    return this.http.post<AtencionResponse>(this.apiUrl, request);
  }

  obtenerPorId(id: number): Observable<AtencionResponse> {
    return this.http.get<AtencionResponse>(`${this.apiUrl}/${id}`);
  }

  // 🔥 NUEVO MÉTODO PARA EL COMPONENTE DE COMISIONES
  obtenerPorPeluquero(peluqueroId: number): Observable<AtencionResponse[]> {
    return this.http.get<AtencionResponse[]>(`${this.apiUrl}/peluquero/${peluqueroId}`);
  }

  iniciarDetalle(id: number, cubiculoId: number, horaInicio: string, usuarioId: number): Observable<any> {
    return this.http.put(
      `${this.apiUrl}/${id}/iniciar-detalle?cubiculoId=${cubiculoId}&horaInicio=${horaInicio}&usuarioId=${usuarioId}`,
      {}
    );
  }

  finalizarDetalle(
    id: number,
    cubiculoId: number,
    horaInicio: string,
    usuarioId: number
  ): Observable<AtencionResponse> {
    return this.http.put<AtencionResponse>(
      `${this.apiUrl}/${id}/finalizar-detalle?cubiculoId=${cubiculoId}&horaInicio=${horaInicio}&usuarioId=${usuarioId}`,
      {}
    );
  }

  private handleError(error: HttpErrorResponse) {
    if (error.error && error.error.message) {
      return throwError(() => new Error(error.error.message));
    }
    return throwError(() => new Error('Ocurrió un error en el servidor.'));
  }

  obtenerPorEstadoYFecha(estado: string, fecha: string): Observable<AtencionResponse[]> {
    return this.http.get<AtencionResponse[]>(`${this.apiUrl}/estado/${estado}/fecha?fecha=${fecha}`);
  }

  confirmarPago(id: number): Observable<AtencionResponse> {
    return this.http.put<AtencionResponse>(`${this.apiUrl}/${id}/confirmar-pago`, {});
  }

  cancelarAtencion(id: number, motivo: string, usuarioId: number): Observable<AtencionResponse> {
    return this.http.put<AtencionResponse>(`${this.apiUrl}/${id}/cancelar`, { motivo, usuarioId });
  }
}