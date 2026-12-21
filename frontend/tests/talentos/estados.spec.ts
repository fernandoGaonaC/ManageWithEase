import { test, expect } from '@playwright/test';
import { mockTalentos, talentoBase } from './talentos-fixtures';

test('muestra el estado de carga y el estado vacío del listado', async ({ page }) => {
  await mockTalentos(page, { initial: [], listDelay: 500 });
  await page.goto('/talentos');
  await expect(page.getByText('Cargando talentos…')).toBeVisible();
  await expect(page.getByRole('heading', { name: 'Talentos' })).toBeVisible();
  await expect(page.getByRole('button', { name: 'Nuevo talento' })).toBeVisible();

  await expect(page.getByText('No hay talentos registrados.')).toBeVisible();
  await expect(page.getByRole('table')).toHaveCount(0);
});

test('muestra el error de listado y mantiene las acciones principales', async ({ page }) => {
  await mockTalentos(page, { listStatus: 500 });
  await page.goto('/talentos');
  await expect(
    page.getByText('No se pudieron cargar los talentos. Verifica que el backend esté activo.'),
  ).toBeVisible();
  await expect(page.getByRole('heading', { name: 'Talentos' })).toBeVisible();
  await expect(page.getByRole('button', { name: 'Nuevo talento' })).toBeVisible();
});
