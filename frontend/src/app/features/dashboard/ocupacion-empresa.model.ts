export interface OcupacionEmpresaItem {
  empresa: string;
  totalTalentos: number;
  ocupacionPromedio: number;
  disponibles: number;
  optimos: number;
  sobrecargados: number;
}

export interface OcupacionEmpresaResumen {
  promedioGeneral: number;
  empresas: OcupacionEmpresaItem[];
}
