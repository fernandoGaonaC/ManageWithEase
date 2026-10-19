export interface Detalle {
  id: number;
  id_planview: number;
  usuario: string;
  porcentaje_participacion: number;
  carga_real: number;
}

export interface DetallePayload {
  id_planview: number;
  usuario: string;
  porcentaje_participacion: number;
  carga_real: number;
}
