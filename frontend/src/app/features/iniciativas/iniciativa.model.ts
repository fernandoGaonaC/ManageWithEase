import { Celula } from '../celulas/celula.model';
import { Talento } from '../talentos/talento.model';

export interface Iniciativa {
  id_planview: number;
  nombre: string;
  estado: string;
  personas: number;
  capacidad: number;
  porcentaje_proyecto?: number | null;
  descripcion: string;
  seguimiento: string;
  fecha_inicio: string;
  fecha_fin: string;
  celula?: Celula;
  talento?: Talento;
}

export interface IniciativaPayload {
  id_planview: number;
  nombre: string;
  estado: string;
  personas: number;
  capacidad: number;
  porcentaje_proyecto: number | null;
  descripcion: string;
  seguimiento: string;
  fecha_inicio: string | null;
  fecha_fin: string | null;
  id_talento: string;
  id_celula: number;
}
