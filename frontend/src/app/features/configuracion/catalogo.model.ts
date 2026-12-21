export type TipoCatalogo = 'CARGO' | 'ROL' | 'ESTADO_INICIATIVA';

export interface CatalogoOpcion {
  id: number;
  tipo: TipoCatalogo;
  valor: string;
  orden: number;
  activo: boolean;
}

export interface CatalogoPayload {
  tipo: TipoCatalogo;
  valor: string;
}
