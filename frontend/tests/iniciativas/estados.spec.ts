import { test, expect } from '@playwright/test';
import { mockIniciativas } from './iniciativas-fixtures';

test('muestra carga y estado vacío', async ({ page }) => {
  await mockIniciativas(page, { initial: [], listDelay: 500 });
  await page.goto('/iniciativas');
  await expect(page.getByText('Cargando iniciativas…')).toBeVisible();
  await expect(page.getByRole('button', { name: /Nueva iniciativa/ })).toBeVisible();

  await expect(page.getByText('No hay iniciativas registradas.')).toBeVisible();
  await expect(page.getByRole('table')).toHaveCount(0);
  await expect(page.locator('app-iniciativa-chart')).toHaveCount(0);
});

test('muestra un error de carga y conserva acciones principales', async ({ page }) => {
  await mockIniciativas(page, { listStatus: 500 });
  await page.goto('/iniciativas');
  await expect(
    page.getByText('No se pudieron cargar las iniciativas. Verifica que el backend esté activo.'),
  ).toBeVisible();
  await expect(page.getByRole('heading', { name: 'Iniciativas' })).toBeVisible();
  await expect(page.getByRole('button', { name: /Nueva iniciativa/ })).toBeVisible();
});
