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

export interface TalentoPayload {
  usuario: string;
  nombre: string;
  empresa: string;
  celular: string;
  cargo: string;
  rol: string;
}
