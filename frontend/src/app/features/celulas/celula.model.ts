export interface Celula {
  id_celula: number;
  nombre: string;
  id_lider: number | null;
  id_tribu: number;
  talento_requerido: number;
}

export interface CelulaPage {
  content: Celula[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
}

export interface CelulaFiltros {
  q?: string;
  tribu?: number;
  lider?: number;
  talentoRequeridoMin?: number;
  talentoRequeridoMax?: number;
}

export interface CelulaPayload {
  nombre: string;
  id_lider: number;
  id_tribu: number;
  talento_requerido: number;
}

export interface ConteoCelula {
  idCelula: number;
  nombreCelula: string;
  totalTalentos: number;
}

export interface CelulaChartData {
  name: string;
  value: number;
}
