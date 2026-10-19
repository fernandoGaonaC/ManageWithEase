import { Tribu } from '../tribus/tribu.model';

export interface Celula {
  id_celula: number;
  nombre: string;
  tribu?: Tribu;
}

export interface CelulaPayload {
  id_celula: number;
  nombre: string;
  id_tribu: number;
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