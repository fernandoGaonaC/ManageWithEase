import { Page, Route } from '@playwright/test';

export interface TalentoData {
  id: number;
  usuario: string;
  nombre: string;
  empresa: string | null;
  celular: string | null;
  ocupacion: number | null;
  cargo: string | null;
  rol: string | null;
}

export const talentoBase: TalentoData = {
  id: 7,
  usuario: 'aperez',
  nombre: 'Ana Pérez',
  empresa: 'Acme',
  celular: '5551234567',
  ocupacion: 72.5,
  cargo: 'Desarrolladora',
  rol: 'Backend',
};

export const talentoSegundo: TalentoData = {
  id: 8,
  usuario: 'lgomez',
  nombre: 'Luis Gómez',
  empresa: 'Northwind',
  celular: '5559876543',
  ocupacion: 100,
  cargo: 'Analista',
  rol: 'QA',
};

export const ocupacionEmpresa = {
  promedioGeneral: 78.5,
  empresas: [
    {
      empresa: 'Acme',
      totalTalentos: 12,
      ocupacionPromedio: 45,
      disponibles: 4,
      optimos: 6,
      sobrecargados: 2,
    },
    {
      empresa: 'Northwind',
      totalTalentos: 8,
      ocupacionPromedio: 91,
      disponibles: 1,
      optimos: 2,
      sobrecargados: 5,
    },
  ],
};

export interface TalentosOptions {
  initial?: TalentoData[];
  listStatus?: number;
  occupancyStatus?: number;
  createStatus?: number;
  updateStatus?: number;
  deleteStatus?: number;
  listDelay?: number;
  occupancyDelay?: number;
  onRequest?: (method: string, pathname: string, searchParams: URLSearchParams) => void;
}

export async function mockTalentos(page: Page, options: TalentosOptions = {}) {
  const talentos = structuredClone(options.initial ?? [talentoBase, talentoSegundo]);
  const requests: Array<{ method: string; pathname: string; searchParams: URLSearchParams }> = [];
  const occupancyRequests: string[] = [];

  await page.route('**/api/talentos**', async (route: Route) => {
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
      const content = talentos.slice(pageIndex * size, (pageIndex + 1) * size);
      await route.fulfill({
        contentType: 'application/json',
        body: JSON.stringify({
          content,
          totalElements: talentos.length,
          totalPages: Math.ceil(talentos.length / size),
          number: pageIndex,
          size,
          first: pageIndex === 0,
          last: (pageIndex + 1) * size >= talentos.length,
        }),
      });
      return;
    }

    if (pathname.endsWith('/rol')) {
      await route.fulfill({
        contentType: 'application/json',
        body: JSON.stringify(['Backend', 'QA', 'Frontend']),
      });
      return;
    }
    if (pathname.endsWith('/cargo')) {
      await route.fulfill({
        contentType: 'application/json',
        body: JSON.stringify(['Desarrolladora', 'Analista', 'Diseñadora']),
      });
      return;
    }

    if (pathname.endsWith('/api/talentos/')) {
      if (method === 'GET') {
        await route.fulfill({ contentType: 'application/json', body: JSON.stringify(talentos) });
        return;
      }
      if (method === 'POST') {
        if (options.createStatus && options.createStatus >= 400) {
          await route.fulfill({ status: options.createStatus, body: 'Error' });
          return;
        }
        const payload = request.postDataJSON();
        const created: TalentoData = {
          id: Math.max(0, ...talentos.map((talento) => talento.id)) + 1,
          ocupacion: null,
          ...payload,
        };
        talentos.push(created);
        await route.fulfill({
          status: 201,
          contentType: 'application/json',
          body: JSON.stringify(created),
        });
        return;
      }
    }

    const id = Number(pathname.split('/').at(-1));
    const index = talentos.findIndex((talento) => talento.id === id);
    if (method === 'GET' && Number.isFinite(id) && index >= 0) {
      await route.fulfill({
        contentType: 'application/json',
        body: JSON.stringify(talentos[index]),
      });
      return;
    }
    if (method === 'PUT') {
      if (options.updateStatus && options.updateStatus >= 400) {
        await route.fulfill({ status: options.updateStatus, body: 'Error' });
        return;
      }
      if (index >= 0) {
        talentos[index] = { ...talentos[index], ...request.postDataJSON() };
      }
      await route.fulfill({
        contentType: 'application/json',
        body: JSON.stringify(talentos[index] ?? {}),
      });
      return;
    }
    if (method === 'DELETE') {
      if (options.deleteStatus && options.deleteStatus >= 400) {
        await route.fulfill({ status: options.deleteStatus, body: 'Error' });
        return;
      }
      if (index >= 0) {
        talentos.splice(index, 1);
      }
      await route.fulfill({ status: 204 });
      return;
    }

    await route.fulfill({ status: 404, body: 'Not found' });
  });

  await page.route('**/api/kpi/ocupacion-empresa', async (route: Route) => {
    occupancyRequests.push(route.request().url());
    if (options.occupancyDelay) {
      await new Promise((resolve) => setTimeout(resolve, options.occupancyDelay));
    }
    if (options.occupancyStatus && options.occupancyStatus >= 400) {
      await route.fulfill({ status: options.occupancyStatus, body: 'Error' });
      return;
    }
    await route.fulfill({
      contentType: 'application/json',
      body: JSON.stringify(ocupacionEmpresa),
    });
  });

  return { talentos, requests, occupancyRequests };
}
