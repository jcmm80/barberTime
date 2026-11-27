import { Injectable, signal, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, tap, switchMap, of } from 'rxjs';
import { Usuario } from '../modelo/usuario';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = '/api/usuarios';
  private http = inject(HttpClient);
  
  // Usamos Signals de Angular 17+ para mantener el estado del usuario
  public usuarioActual = signal<Usuario | null>(null);

  constructor() {
    // Recuperar sesión si recargamos la página
    const userStr = localStorage.getItem('usuario');
    if (userStr) {
      this.usuarioActual.set(JSON.parse(userStr));
    }
  }

  // Login normal
  login(login: string, password: string): Observable<any> {
    const params = new HttpParams().set('login', login).set('password', password);
    
    return this.http.post<any>(`${this.apiUrl}/login`, null, { params }).pipe(
      switchMap(user => {
        // Si es Administrador y no viene el peluqueriaId, lo buscamos
        if (user.tipo === 'Administrador' && !user.peluqueriaId) {
          return this.http.get<any>(`/api/administradores/${user.id}`).pipe(
            switchMap(adminData => {
              user.peluqueriaId = adminData.peluqueriaId;
              return of(user);
            })
          );
        }
        return of(user);
      }),
      tap(user => this.guardarSesion(user))
    );
  }

  // Login Rápido (Clientes)
  loginRapido(email: string): Observable<any> {
    const params = new HttpParams().set('email', email);
    return this.http.post<any>(`${this.apiUrl}/login-rapido`, null, { params }).pipe(
      tap(user => this.guardarSesion(user))
    );
  }

  private guardarSesion(user: any) {
    this.usuarioActual.set(user);
    localStorage.setItem('usuario', JSON.stringify(user));
  }

  logout() {
    this.usuarioActual.set(null);
    localStorage.removeItem('usuario');
  }
  
  getPeluqueriaId(): number {
    // Intenta obtenerlo del signal o del localStorage
    const user = this.usuarioActual() || this.obtenerUsuarioLocal();
    // Retorna el ID o 0 si no lo encuentra
    return user.peluqueriaId || 0; 
  }

  // Método auxiliar para obtener el usuario actual desde el localStorage
  obtenerUsuarioLocal(): any {
    return JSON.parse(localStorage.getItem('usuario') || '{}');
  }
}