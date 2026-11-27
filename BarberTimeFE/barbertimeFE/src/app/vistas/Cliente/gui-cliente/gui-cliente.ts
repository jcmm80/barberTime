import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { PeluqueriaService } from '../../../services/peluqueria-services'; 
import { PanelEventos } from '../../Administrador/panel-eventos/panel-eventos'; 
import { PerfilCliente } from '../perfil-cliente/perfil-cliente';

@Component({
  selector: 'app-gui-cliente',
  standalone: true,
  imports: [CommonModule, FormsModule, PanelEventos, PerfilCliente],
  templateUrl: './gui-cliente.html',
  styleUrls: ['./gui-cliente.scss']
})
export class GuiCLiente implements OnInit {
  private peluqueriaService: PeluqueriaService = inject(PeluqueriaService);
  private cdr = inject(ChangeDetectorRef);

  activeTab: 'buscar' | 'historico' | 'perfil' = 'buscar';
  
  centrosDeBelleza: any[] = [];
  centrosFiltrados: any[] = [];
  filtroBusqueda: string = '';

  negocioActivoId: number | null = null;
  negocioActivoNombre: string = '';

  ngOnInit() {
    this.cargarCentros();
  }

  cargarCentros() {
    this.peluqueriaService.obtenerTodas().subscribe({
      next: (data) => {
        this.centrosDeBelleza = data;
        this.centrosFiltrados = data;
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Error cargando centros de belleza', err)
    });
  }

  filtrarCentros() {
    if (!this.filtroBusqueda) {
      this.centrosFiltrados = [...this.centrosDeBelleza];
      return;
    }
    const busqueda = this.filtroBusqueda.toLowerCase();
    this.centrosFiltrados = this.centrosDeBelleza.filter(c => 
      c.nombre.toLowerCase().includes(busqueda) || 
      (c.direccion && c.direccion.toLowerCase().includes(busqueda))
    );
  }

  cambiarTab(tab: 'buscar' | 'historico' | 'perfil') {
    this.activeTab = tab;
    this.negocioActivoId = null; 

    // 🔥 Le damos 50ms a Angular para que pinte el nuevo componente y luego subimos el scroll
    setTimeout(() => {
      const content = document.querySelector('.app-content');
      if (content) {
        content.scrollTop = 0;
      }
      window.scrollTo(0, 0); // Por si acaso hay un scroll a nivel de ventana
    }, 50);

    this.cdr.detectChanges();
  }

  seleccionarNegocio(negocio: any) {
    this.negocioActivoId = negocio.id;
    this.negocioActivoNombre = negocio.nombre;
    this.cdr.detectChanges();
  }

  volverAlMarketplace() {
    this.negocioActivoId = null;
    this.negocioActivoNombre = '';
    this.cdr.detectChanges();
  }
}