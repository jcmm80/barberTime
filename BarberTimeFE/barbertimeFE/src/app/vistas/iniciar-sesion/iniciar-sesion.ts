import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth-service'; // Ajusta la ruta si es necesario

@Component({
  selector: 'app-iniciar-sesion',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './iniciar-sesion.html',
  styleUrls: ['./iniciar-sesion.scss']
})
export class IniciarSesionComponent {
  private authService = inject(AuthService);
  private router = inject(Router);

  // Rol seleccionado en la interfaz ('ADMIN' o 'CLIENTE')
  rolSeleccionado: string = 'ADMIN'; 
  
  // Objeto para enlazar con los campos del HTML
  credenciales = {
    username: '',
    password: ''
  };

  cambiarRol(rol: string) {
    this.rolSeleccionado = rol;
    // Limpiamos los campos al cambiar de pestaña
    this.credenciales.username = '';
    this.credenciales.password = '';
  }

  iniciarSesion() {
    // CORRECCIÓN: Se pasan los argumentos por separado (string, string)
    this.authService.login(this.credenciales.username, this.credenciales.password).subscribe({
      next: (response: any) => {
        console.log('Login exitoso', response);
        
        // Obtenemos el rol de la respuesta (puede venir como 'rol', 'role' o 'tipo')
        const rolBackend = response.rol || response.role || response.tipo;

        // Redirigimos al panel correspondiente
        if (rolBackend === 'Cliente' || rolBackend === 'CLIENTE') {
          this.router.navigate(['/gui-cliente']);
        } else if (rolBackend === 'Peluquero' || rolBackend === 'PELUQUERO') {
          this.router.navigate(['/gui-peluquero']);
        } else if (rolBackend === 'Administrador' || rolBackend === 'ADMINISTRADOR') {
          this.router.navigate(['/gui-administrador']);
        } else if (rolBackend === 'Super' || rolBackend === 'SUPER') {
          this.router.navigate(['/gui-super']);
        } else {
          alert('Rol no reconocido. Contacta al administrador.');
        }
      },
      error: (err) => {
        console.error('Error en login', err);
        // Mostramos el mensaje de error que venga del backend o uno por defecto
        const mensajeError = err.error?.message || 'Credenciales incorrectas o usuario no encontrado.';
        alert(mensajeError);
      }
    });
  }
}