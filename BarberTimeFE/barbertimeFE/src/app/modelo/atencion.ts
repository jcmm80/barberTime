export interface DetalleAtencionRequest {
  servicioId: number;
  peluqueroId: number | null;
  cubiculoId: number;
  horaInicio: string;
  horaFin: string;
}

export interface AtencionRequest {
  fecha: string;
  horaInicio: string;
  clienteId: number;
  peluqueriaId: number;
  detalles: DetalleAtencionRequest[];
}

// 🔥 NUEVA INTERFAZ: Para tipar los servicios dentro de la atención
export interface DetalleAtencionResponse {
  id: number;
  servicioId?: number;
  servicioNombre?: string;
  peluqueroId?: number;
  peluqueroNombre?: string;
  cubiculoId?: number;
  cubiculoNombre?: string;
  horaInicio?: string;
  horaFin?: string;
  estado?: string;
  precio?: number;
}

export interface AtencionResponse {
  id: number;
  fecha: string;
  horaInicio: string;
  horaFin: string;
  estado: string;
  descuento: number;
  clienteId: number;
  clienteNombre: string;
  duracionReal?: number | null;
  
  // 🔥 PROPIEDADES AGREGADAS PARA EL GESTOR DE PAGOS
  detalles?: DetalleAtencionResponse[];
  fechaPago?: string | null;
  horaPago?: string | null;

  // 🔥 NUEVAS PROPIEDADES PARA LA CANCELACIÓN
  motivoCancelacion?: string | null;
  fechaCancelacion?: string | null;
  usuarioCancelacionId?: number | null;
  
  // Puedes mantener otros campos que tengas
  [key: string]: any; 
}