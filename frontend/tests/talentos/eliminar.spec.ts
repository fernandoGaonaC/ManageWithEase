import { test, expect } from '@playwright/test';
import { mockTalentos, talentoBase } from './talentos-fixtures';

test('cancelar la eliminación conserva el talento', async ({ page }) => {
  const { talentos, requests } = await mockTalentos(page);
  await page.goto('/talentos');
  const row = page.getByRole('row').filter({ hasText: talentoBase.usuario });
  await row.getByRole('button', { name: 'Eliminar' }).click();

  await expect(
    page.getByText(
      new RegExp(
        `¿Seguro que deseas eliminar a "${talentoBase.nombre}" \\(${talentoBase.usuario}\\)`,
      ),
    ),
  ).toBeVisible();
  await page.getByRole('button', { name: 'Cancelar' }).click();
  await expect(page.getByText(talentoBase.nombre, { exact: true })).toBeVisible();
  expect(talentos).toHaveLength(2);
  expect(requests.filter((request) => request.method === 'DELETE')).toHaveLength(0);
});

test('confirmar eliminación retira el talento y muestra errores del backend', async ({ page }) => {
  const { talentos, requests } = await mockTalentos(page);
  await page.goto('/talentos');
  const row = page.getByRole('row').filter({ hasText: talentoBase.usuario });
  await row.getByRole('button', { name: 'Eliminar' }).click();
  await page.getByRole('button', { name: 'Eliminar' }).last().click();

  await expect(page.getByText('Talento eliminado.')).toBeVisible();
  await expect(page.getByText(talentoBase.nombre, { exact: true })).toHaveCount(0);
  expect(talentos).toHaveLength(1);
  expect(
    requests.some((request) => request.method === 'DELETE' && request.pathname.endsWith('/7')),
  ).toBe(true);

  await mockTalentos(page, { deleteStatus: 500 });
  await page.goto('/talentos');
  const errorRow = page.getByRole('row').filter({ hasText: talentoBase.usuario });
  await errorRow.getByRole('button', { name: 'Eliminar' }).click();
  await page.getByRole('button', { name: 'Eliminar' }).last().click();
  await expect(page.getByText('No se pudo eliminar el talento.')).toBeVisible();
  await expect(page.getByText(talentoBase.nombre, { exact: true })).toBeVisible();
});
