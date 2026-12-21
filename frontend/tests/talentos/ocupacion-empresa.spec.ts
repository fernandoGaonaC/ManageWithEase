import { test, expect } from '@playwright/test';
import { mockTalentos, talentoBase } from './talentos-fixtures';

test('muestra el gráfico y el promedio de ocupación por empresa', async ({ page }) => {
  await mockTalentos(page);
  await page.goto('/talentos');

  const chart = page.locator('app-ocupacion-empresa-chart');
  await expect(chart.getByText('Ocupación de talento por empresa')).toBeVisible();
  await expect(chart.getByText(/Promedio general: 78,5%/)).toBeVisible();
  await expect(chart).toContainText('Acme');
  await expect(chart).toContainText('Northwind');
  await expect(chart).toContainText('Disponible (<50%)');
  await expect(chart).toContainText('Óptima (50-85%)');
  await expect(chart).toContainText('Sobrecargada (>85%)');
  await expect(page.getByText(talentoBase.nombre, { exact: true })).toBeVisible();
});

test('muestra el estado vacío del gráfico sin ocultar el listado', async ({ page }) => {
  await mockTalentos(page);
  await page.route('**/api/kpi/ocupacion-empresa', async (route) => {
    await route.fulfill({
      contentType: 'application/json',
      body: JSON.stringify({ promedioGeneral: 0, empresas: [] }),
    });
  });
  await page.goto('/talentos');

  await expect(
    page.getByText('No hay talentos registrados para comparar por empresa.'),
  ).toBeVisible();
  await expect(page.getByRole('heading', { name: 'Talentos' })).toBeVisible();
  await expect(page.getByText(talentoBase.nombre, { exact: true })).toBeVisible();
});

test('un error del gráfico no bloquea la tabla y deja visible el estado de carga actual', async ({
  page,
}) => {
  await mockTalentos(page, { occupancyStatus: 500 });
  await page.goto('/talentos');

  await expect(page.getByText('Ocupación de talento por empresa')).toHaveCount(0);
  await expect(page.getByText('Cargando ocupación...')).toBeVisible();
  await expect(page.getByRole('heading', { name: 'Talentos' })).toBeVisible();
  await expect(page.getByText(talentoBase.nombre, { exact: true })).toBeVisible();
});
