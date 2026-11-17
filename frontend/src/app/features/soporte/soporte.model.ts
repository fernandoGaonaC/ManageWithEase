export interface Soporte {
  id_soporte: number;
  fecha_inicio: string | null;
  fecha_fin: string | null;
  id_talento: number;
}

export interface SoportePayload {
  fecha_inicio: string | null;
  fecha_fin: string | null;
  id_talento: number;
}
