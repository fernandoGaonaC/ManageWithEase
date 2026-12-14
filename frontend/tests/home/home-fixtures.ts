import { Page, Route } from '@playwright/test';

export const kpis = [
  {
    id: 'talentos',
    label: 'Talentos',
    value: 24,
    subtitle: 'Colaboradores activos',
    icon: 'group',
    tone: 'accent',
    progress: 75,
    badge: 'ACTIVO',
    footerLabel: 'Disponibles',
    footerValue: 6,
    link: '/talentos',
  },
  {
    id: 'iniciativas',
    label: 'Iniciativas',
    value: 8,
    icon: 'rocket_launch',
    tone: 'success',
    progress: 120,
  },
];

export const ocupacionOk = {
  promedioGeneral: 82,
  empresas: [
    {
      empresa: 'Empresa demo',
      totalTalentos: 10,
      ocupacionPromedio: 82,
      disponibles: 2,
      optimos: 5,
      sobrecargados: 3,
    },
  ],
};

export async function mockHomeApis(
  page: Page,
  options: {
    kpis?: unknown;
    kpiStatus?: number;
    ocupacion?: unknown;
    ocupacionStatus?: number;
    seguimiento?: unknown;
    seguimientoStatus?: number;
  } = {},
) {
  await page.route('**/api/kpi/', async (route: Route) => {
    await route.fulfill({
      status: options.kpiStatus ?? 200,
      contentType: 'application/json',
      body: JSON.stringify(options.kpis ?? kpis),
    });
  });
  await page.route('**/api/kpi/ocupacion-empresa', async (route: Route) => {
    await route.fulfill({
      status: options.ocupacionStatus ?? 200,
      contentType: 'application/json',
      body: JSON.stringify(options.ocupacion ?? ocupacionOk),
    });
  });
  await page.route('**/api/talentos/seguimiento**', async (route: Route) => {
    await route.fulfill({
      status: options.seguimientoStatus ?? 200,
      contentType: 'application/json',
      body: JSON.stringify(
        options.seguimiento ?? {
          content: [
            { usuario: 'ana', cargo: 'Desarrolladora', rol: 'Backend', ocupacion: 100 },
            { usuario: 'luis', cargo: null, rol: null, ocupacion: 85 },
            { usuario: 'marta', cargo: 'Analista', rol: 'QA', ocupacion: 79 },
          ],
          totalElements: 3,
        },
      ),
    });
  });
}
