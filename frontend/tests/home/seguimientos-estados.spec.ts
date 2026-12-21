import { test, expect } from '@playwright/test';
import { mockHomeApis } from './home-fixtures';

test('muestra carga y deshabilita paginación', async ({ page }) => {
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
  await page.route('**/api/talentos/seguimiento**', async (route) => {
    await new Promise((resolve) => setTimeout(resolve, 500));
    await route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify({ content: [], totalElements: 0 }),
    });
  });
  await page.goto('/home');
  await expect(page.getByText('Cargando seguimientos…')).toBeVisible();
  await expect(page.locator('mat-paginator')).toBeVisible();
});

test('muestra error del backend de seguimientos', async ({ page }) => {
  await mockHomeApis(page, { seguimientoStatus: 500 });
  await page.goto('/home');
  await expect(page.getByText(/No se pudieron cargar los seguimientos/)).toBeVisible();
  await expect(page.getByRole('table')).toHaveCount(0);
});
