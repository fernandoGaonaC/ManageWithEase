import { Talento } from '../talentos/talento.model';

export interface Soporte {
  id_soporte: number;
  fecha_inicio: string;
  fecha_fin: string;
  talento?: Talento;
}

export interface SoportePayload {
  id_soporte: number;
  fecha_inicio: string | null;
  fecha_fin: string | null;
  id_talento: string;
}
