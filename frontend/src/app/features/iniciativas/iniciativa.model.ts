export interface Iniciativa {
  id: number;
  id_planview: number;
  nombre: string;
  estado: string;
  personas: number;
  capacidad: number;
  porcentaje_proyecto?: number | null;
  descripcion: string | null;
  seguimiento: string | null;
  fecha_inicio: string | null;
  fecha_fin: string | null;
  id_talento: number;
  id_celula: number;
}

export interface IniciativaPage {
  content: Iniciativa[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
}

export interface IniciativaFiltros {
  q?: string;
  estados?: string[];
  celula?: number;
  lider?: number;
}

export interface IniciativaPayload {
  id_planview: number;
  nombre: string;
  estado: string;
  personas: number;
  capacidad: number;
  descripcion: string;
  seguimiento: string;
  fecha_inicio: string | null;
  fecha_fin: string | null;
  id_talento: number;
  id_celula: number;
}
