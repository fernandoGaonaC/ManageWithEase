import { Page, Route } from '@playwright/test';

export interface IniciativaData {
  id: number;
  id_planview: number;
  nombre: string;
  estado: string;
  personas: number;
  capacidad: number;
  porcentaje_proyecto: number;
  descripcion: string;
  seguimiento: string;
  fecha_inicio: string;
  fecha_fin: string;
  id_talento: number;
  id_celula: number;
}

export const iniciativaBase: IniciativaData = {
  id: 1,
  id_planview: 501,
  nombre: 'Migración de plataforma',
  estado: 'En progreso',
  personas: 3,
  capacidad: 4,
  porcentaje_proyecto: 0.625,
  descripcion: 'Modernización de servicios',
  seguimiento: 'Avance según plan',
  fecha_inicio: '2026-01-15',
  fecha_fin: '2026-06-30',
  id_talento: 7,
  id_celula: 3,
};

export const iniciativaSegunda: IniciativaData = {
  ...iniciativaBase,
  id: 2,
  id_planview: 502,
  nombre: 'Automatización de reportes',
  estado: 'Nueva',
  porcentaje_proyecto: 0.1,
  fecha_inicio: '2026-02-01',
  fecha_fin: '2026-08-15',
  id_talento: 8,
  id_celula: 4,
};

export const celulas = [
  { id_celula: 3, nombre: 'Célula Norte', id_lider: 7, id_tribu: 1, talento_requerido: 4 },
  { id_celula: 4, nombre: 'Célula Sur', id_lider: 8, id_tribu: 1, talento_requerido: 3 },
];

export const talentos = [
  { id: 7, usuario: 'ana', nombre: 'Ana Pérez', empresa: 'Acme', celular: null },
  { id: 8, usuario: 'luis', nombre: 'Luis Gómez', empresa: 'Acme', celular: null },
];

export interface IniciativasOptions {
  initial?: IniciativaData[];
  listStatus?: number;
  fullListStatus?: number;
  createStatus?: number;
  updateStatus?: number;
  deleteStatus?: number;
  listDelay?: number;
  onRequest?: (method: string, pathname: string, searchParams: URLSearchParams) => void;
}

export async function mockIniciativas(page: Page, options: IniciativasOptions = {}) {
  const iniciativas = structuredClone(options.initial ?? [iniciativaBase, iniciativaSegunda]);
  const requests: Array<{ method: string; pathname: string; searchParams: URLSearchParams }> = [];

  await page.route('**/api/celula/', async (route: Route) => {
    await route.fulfill({ contentType: 'application/json', body: JSON.stringify(celulas) });
  });
  await page.route('**/api/talentos/', async (route: Route) => {
    await route.fulfill({ contentType: 'application/json', body: JSON.stringify(talentos) });
  });
  await page.route('**/api/iniciativa**', async (route: Route) => {
    const request = route.request();
    const url = new URL(request.url());
    const method = request.method();
    const pathname = url.pathname;
    requests.push({ method, pathname, searchParams: url.searchParams });
    options.onRequest?.(method, pathname, url.searchParams);

    if (pathname.endsWith('/paginado')) {
      if (options.listDelay) {
        await new Promise((resolve) => setTimeout(resolve, options.listDelay));
      }
      if (options.listStatus && options.listStatus >= 400) {
        await route.fulfill({ status: options.listStatus, body: 'Error' });
        return;
      }

      const pageIndex = Number(url.searchParams.get('page') ?? 0);
      const size = Number(url.searchParams.get('size') ?? 10);
      const content = iniciativas.slice(pageIndex * size, (pageIndex + 1) * size);
      await route.fulfill({
        contentType: 'application/json',
        body: JSON.stringify({
          content,
          totalElements: iniciativas.length,
          totalPages: Math.ceil(iniciativas.length / size),
          number: pageIndex,
          size,
          first: pageIndex === 0,
          last: (pageIndex + 1) * size >= iniciativas.length,
        }),
      });
      return;
    }

    if (pathname.endsWith('/api/iniciativa/')) {
      if (method === 'GET') {
        await route.fulfill({
          status: options.fullListStatus ?? 200,
          contentType: 'application/json',
          body: JSON.stringify(iniciativas),
        });
        return;
      }

      if (method === 'POST') {
        if (options.createStatus && options.createStatus >= 400) {
          await route.fulfill({ status: options.createStatus, body: 'Error' });
          return;
        }
        const payload = request.postDataJSON();
        const created: IniciativaData = {
          ...iniciativaBase,
          ...payload,
          id: Math.max(0, ...iniciativas.map((item) => item.id)) + 1,
          id_planview: payload.id_planview,
        };
        iniciativas.push(created);
        await route.fulfill({
          status: 201,
          contentType: 'application/json',
          body: JSON.stringify(created),
        });
        return;
      }
    }

    const id = Number(pathname.split('/').at(-1));
    const index = iniciativas.findIndex((item) => item.id_planview === id);
    if (method === 'GET' && index >= 0) {
      await route.fulfill({
        contentType: 'application/json',
        body: JSON.stringify(iniciativas[index]),
      });
      return;
    }
    if (method === 'PUT') {
      if (options.updateStatus && options.updateStatus >= 400) {
        await route.fulfill({ status: options.updateStatus, body: 'Error' });
        return;
      }
      if (index >= 0) {
        iniciativas[index] = { ...iniciativas[index], ...request.postDataJSON() };
      }
      await route.fulfill({
        contentType: 'application/json',
        body: JSON.stringify(iniciativas[index] ?? {}),
      });
      return;
    }
    if (method === 'DELETE') {
      if (options.deleteStatus && options.deleteStatus >= 400) {
        await route.fulfill({ status: options.deleteStatus, body: 'Error' });
        return;
      }
      if (index >= 0) {
        iniciativas.splice(index, 1);
      }
      await route.fulfill({ status: 204 });
      return;
    }

    await route.fulfill({ status: 404, body: 'Not found' });
  });

  return { iniciativas, requests };
}
