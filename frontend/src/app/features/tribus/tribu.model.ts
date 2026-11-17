export interface Tribu {
  id_tribu: number;
  nombre: string;
  id_lider?: number | null;
  Codigo: string | null;
}

export interface TribuPayload {
  nombre: string;
  id_lider: number | null;
  Codigo: string | null;
}
