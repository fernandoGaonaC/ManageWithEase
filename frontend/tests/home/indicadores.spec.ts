import { test, expect } from '@playwright/test';
import { kpis, mockHomeApis } from './home-fixtures';

test('muestra indicadores válidos y navega desde una tarjeta enlazada', async ({ page }) => {
  await mockHomeApis(page);
  await page.goto('/home');
  const tarjetaTalentos = page.locator('app-kpi-card').filter({ hasText: 'Talentos' });
  await expect(tarjetaTalentos).toBeVisible();
  await expect(page.getByText('24', { exact: true })).toBeVisible();
  await expect(page.getByText('ACTIVO', { exact: true })).toBeVisible();
  await expect(page.getByRole('progressbar').first()).toHaveAttribute('aria-valuenow', '75');

  await tarjetaTalentos.click();
  await expect(page).toHaveURL(/\/talentos$/);
});

test('muestra el estado de error de indicadores', async ({ page }) => {
  await mockHomeApis(page, { kpis: [], kpiStatus: 500 });
  await page.goto('/home');
  await expect(
    page.getByText('No se pudieron cargar los indicadores administrativos.'),
  ).toBeVisible();
  await expect(page.getByText('Talentos con mayor ocupación')).toBeVisible();
  await expect(page.locator('app-kpi-card')).toHaveCount(0);
});
