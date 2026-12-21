import { test, expect } from '@playwright/test';
import { mockHomeApis } from './home-fixtures';

test('paginación solicita la segunda página y continúa las posiciones', async ({ page }) => {
  let requestedPage = '0';
  await page.route('**/api/talentos/seguimiento**', async (route) => {
    const url = new URL(route.request().url());
    requestedPage = url.searchParams.get('page') ?? '0';
    const pageIndex = Number(requestedPage);
    await route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify({
        content: Array.from({ length: 5 }, (_, index) => ({
          usuario: `talento-${pageIndex * 5 + index + 1}`,
          cargo: 'Ingeniero',
          rol: 'Developer',
          ocupacion: 70,
        })),
        totalElements: 10,
      }),
    });
  });
  await page.route('**/api/kpi/', async (route) => {
    await route.fulfill({ status: 200, contentType: 'application/json', body: '[]' });
  });
  await page.route('**/api/kpi/ocupacion-empresa', async (route) => {
    await route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify({ promedioGeneral: 0, empresas: [] }),
    });
  });

  await page.goto('/home');
  await expect(page.getByText('talento-1')).toBeVisible();
  await page.locator('button.mat-mdc-paginator-navigation-next').click();
  await expect(page.getByText('talento-6')).toBeVisible();
  await expect(requestedPage).toBe('1');

  const nextRequest = page.waitForRequest((request) =>
    request.url().includes('/api/talentos/seguimiento'),
  );
  await page.reload();
  await nextRequest;
});

test('mantiene estado vacío sin filas falsas', async ({ page }) => {
  await mockHomeApis(page, {
    seguimiento: { content: [], totalElements: 0 },
  });
  await page.goto('/home');
  await expect(page.getByText('No hay seguimientos disponibles.')).toBeVisible();
  await expect(page.getByRole('table')).toHaveCount(0);
});
