export interface Talento {
  id: number;
  usuario: string;
  nombre: string;
  empresa: string | null;
  celular: string | null;
  ocupacion?: number | null;
  cargo?: string | null;
  rol?: string | null;
}

export interface TalentoPage {
  content: Talento[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
}

export interface TalentoFiltros {
  q?: string;
  empresa?: string;
  cargo?: string;
  rol?: string;
  ocupacionMin?: number;
  ocupacionMax?: number;
}

export interface TalentoPayload {
  usuario: string;
  nombre: string;
  empresa: string;
  celular: string;
  cargo: string;
  rol: string;
}
