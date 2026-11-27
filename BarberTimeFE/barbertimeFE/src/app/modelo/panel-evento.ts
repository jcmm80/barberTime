export interface PanelEventoResponse {
  cubiculoId: number;
  nombreCubiculo: string;
  horaInicio: string;
  horaFin: string;
  estado: 'DISPONIBLE' | 'OCUPADO' | 'AGENDADO' | 'BLOQUEADO';
  estadoAtencion?: string;
  atencionId?: number;
  detalle: string;
  servicioNombre?: string;
  peluqueroNombre?: string;
  minutosRestantes: number | null;

  peluqueroId?: number; 
  
  // Propiedades agregadas para la visualización de detalles
  duracionReal?: number | null;
  horaInicioServicio?: string;
  horaFinServicio?: string;
  horaFinReal?: string;
  
  // 🔥 PROPIEDAD AGREGADA PARA EL GESTOR DE PAGOS
  horaPago?: string; 
}