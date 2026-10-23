export interface TalentoCelula {
  id: number;
  celula: {
    id_celula: number;
    nombre: string;
  };
  talento: {
    usuario: string;
    nombre: string;
  };
}

export interface TalentoCelulaPayload {
  id_celula: number;
  id_talento: string;
}