import { Routes } from '@angular/router';
import { authGuard } from './guards/auth-guard';

export const routes: Routes = [
  { path: '', redirectTo: 'iniciar-sesion', pathMatch: 'full' },

  {
    path: 'iniciar-sesion',
    loadComponent: () => import('./vistas/iniciar-sesion/iniciar-sesion').then(m => m.IniciarSesionComponent)
  },

  // NUEVA RUTA PÚBLICA PARA EL REGISTRO DE CLIENTES
  {
    path: 'registro-cliente',
    loadComponent: () => import('./vistas/Cliente/registro-cliente/registro-cliente').then(m => m.RegistroCliente)
  },

  {
    path: 'gui-super',
    loadComponent: () => import('./vistas/Super/gui-super/gui-super').then(m => m.GuiSuper),
    canActivate: [authGuard(['Super'])],
    children: [
      { path: '', redirectTo: 'peluquerias', pathMatch: 'full' },
      { path: 'peluquerias', loadComponent: () => import('./vistas/Super/gestor-peluqueria/gestor-peluqueria').then(m => m.GestorPeluqueria) },
      { path: 'administradores', loadComponent: () => import('./vistas/Super/gestor-administradores/gestor-administradores').then(m => m.GestorAdministradores) },
      { path: 'licencias', loadComponent: () => import('./vistas/Super/gestor-licencias/gestor-licencias').then(m => m.GestorLicencias) }
    ]
  },

  {
    path: 'gui-administrador',
    loadComponent: () => import('./vistas/Administrador/gui-administrador/gui-administrador').then(m => m.GuiAdministrador),
    canActivate: [authGuard(['Administrador'])],
    children: [
      { path: '', redirectTo: 'perfil', pathMatch: 'full' },
      {
        path: 'perfil',
        loadComponent: () => import('./vistas/Administrador/perfil-admin/perfil-admin').then(m => m.PerfilAdmin)
      },
      {
        path: 'servicios',
        loadComponent: () => import('./vistas/Administrador/gestor-servicios/gestor-servicios').then(m => m.GestorServicios)
      },
      {
        path: 'cubiculos',
        loadComponent: () => import('./vistas/Administrador/gestor-cubiculos/gestor-cubiculos').then(m => m.GestorCubiculos)
      },
      {
        path: 'horarios',
        loadComponent: () => import('./vistas/Administrador/gestor-horario/gestor-horario').then(m => m.GestorHorario)
      },
      {
        path: 'agenda-cubiculos',
        loadComponent: () => import('./vistas/Administrador/gestor-agenda-cubiculo/gestor-agenda-cubiculo').then(m => m.GestorAgendaCubiculo)
      },
      {
        path: 'panel-eventos',
        loadComponent: () => import('./vistas/Administrador/linea-tiempo-admin/linea-tiempo-admin').then(m => m.LineaTiempoAdmin)
      },
      {
        path: 'peluqueros',
        loadComponent: () => import('./vistas/Administrador/gestor-peluquero/gestor-peluquero').then(m => m.GestorPeluquero)
      },
      {
        path: 'gestor-pagos',
        loadComponent: () => import('./vistas/Administrador/gestor-pagos/gestor-pagos').then(m => m.GestorPagos)
      },
      {
        path: 'prestamos',
        loadComponent: () => import('./vistas/Administrador/gestor-prestamos/gestor-prestamos').then(m => m.GestorPrestamos)
      },
      {
        path: 'cancelar-atencion',
        loadComponent: () => import('./vistas/Componentes/cancelar-atencion/cancelar-atencion').then(m => m.CancelarAtencion)
      },
      {
        path: 'categorias',
        loadComponent: () => import('./vistas/Administrador/gestor-categorias/gestor-categorias').then(m => m.GestorCategorias)
      },
      {
        path: 'productos',
        loadComponent: () => import('./vistas/Administrador/gestor-productos/gestor-productos').then(m => m.GestorProductos)
      },
      {
        path: 'proveedores',
        loadComponent: () => import('./vistas/Administrador/gestor-proveedor/gestor-proveedor').then(m => m.GestorProveedor)
      },
      {
        path: 'compras',
        loadComponent: () => import('./vistas/Administrador/gestor-compras/gestor-compras').then(m => m.GestorCompras)
      }
    ]
  },

  {
    path: 'gui-peluquero',
    loadComponent: () => import('./vistas/Peluquero/gui-peluquero/gui-peluquero').then(m => m.GuiPeluquero),
    canActivate: [authGuard(['Peluquero'])],
    children: [
      { path: '', redirectTo: 'linea-tiempo', pathMatch: 'full' },
      {
        path: 'linea-tiempo',
        loadComponent: () => import('./vistas/Peluquero/linea-tiempo-peluquero/linea-tiempo-peluquero').then(m => m.LineaTiempoPeluquero)
      },
      {
        path: 'crear-atencion',
        loadComponent: () => import('./vistas/Peluquero/crear-atencion/crear-atencion').then(m => m.CrearAtencion)
      },
      // 🔥 NUEVA RUTA DE COMISIONES AGREGADA AQUÍ
      {
        path: 'comisiones',
        loadComponent: () => import('./vistas/Peluquero/comisiones/comisiones').then(m => m.Comisiones)
      },
      {
        path: 'prestamos',
        loadComponent: () => import('./vistas/Peluquero/prestamos/prestamos').then(m => m.Prestamos)
      },
      {
        path: 'perfil',
        loadComponent: () => import('./vistas/Peluquero/perfil-peluquero/perfil-peluquero').then(m => m.PerfilPeluquero)
      }
    ]
  },

  // RUTAS HIJAS PARA EL CLIENTE
  {
    path: 'gui-cliente',
    loadComponent: () => import('./vistas/Cliente/gui-cliente/gui-cliente').then(m => m.GuiCLiente),
    canActivate: [authGuard(['Cliente'])],
    children: [
      { path: '', redirectTo: 'mi-perfil', pathMatch: 'full' },
      {
        path: 'mi-perfil',
        loadComponent: () => import('./vistas/Cliente/registro-cliente/registro-cliente').then(m => m.RegistroCliente)
      }
    ]
  },

  { path: '**', redirectTo: 'iniciar-sesion' }
];