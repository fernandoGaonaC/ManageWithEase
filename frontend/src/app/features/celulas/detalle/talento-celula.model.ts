export interface TalentoCelula {
  id: number;
  id_celula: number;
  id_talento: number;
  rol_celula?: string | null;
}

export interface TalentoCelulaPayload {
  id_celula: number;
  id_talento: number;
  rol_celula?: string | null;
}
