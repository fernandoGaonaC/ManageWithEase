import { test, expect } from '@playwright/test';
import { iniciativaBase, mockIniciativas } from './iniciativas-fixtures';

test('cancelar eliminación mantiene la iniciativa', async ({ page }) => {
  const { iniciativas, requests } = await mockIniciativas(page);
  await page.goto('/iniciativas');
  const row = page.getByRole('row').filter({ hasText: iniciativaBase.nombre });
  await row.getByRole('button', { name: 'Eliminar' }).click();

  await expect(
    page.getByText(
      new RegExp(`¿Seguro que deseas eliminar la iniciativa "${iniciativaBase.nombre}"`),
    ),
  ).toBeVisible();
  await page.getByRole('button', { name: 'Cancelar' }).click();
  await expect(page.getByText(iniciativaBase.nombre, { exact: true })).toBeVisible();
  expect(iniciativas).toHaveLength(2);
  expect(requests.filter((request) => request.method === 'DELETE')).toHaveLength(0);
});

test('confirmar eliminación actualiza la tabla', async ({ page }) => {
  const { iniciativas, requests } = await mockIniciativas(page);
  await page.goto('/iniciativas');
  const row = page.getByRole('row').filter({ hasText: iniciativaBase.nombre });
  await row.getByRole('button', { name: 'Eliminar' }).click();
  const dialog = page.getByRole('dialog');
  await dialog.getByRole('button', { name: 'Eliminar' }).click();

  await expect(page.getByText('Iniciativa eliminada.')).toBeVisible();
  await expect(dialog).toBeHidden();
  await expect(page.getByText(iniciativaBase.nombre, { exact: true })).toHaveCount(0);
  expect(iniciativas).toHaveLength(1);
  expect(
    requests.some((request) => request.method === 'DELETE' && request.pathname.endsWith('/501')),
  ).toBe(true);
});

test('notifica el error del backend al no poder eliminar', async ({ page }) => {
  await mockIniciativas(page, { deleteStatus: 500 });
  await page.goto('/iniciativas');
  const secondRow = page.getByRole('row').filter({ hasText: iniciativaBase.nombre });
  await secondRow.getByRole('button', { name: 'Eliminar' }).click();
  const dialog = page.getByRole('dialog');
  await dialog.getByRole('button', { name: 'Eliminar' }).click();
  await expect(page.getByText('No se pudo eliminar la iniciativa.')).toBeVisible();
  await expect(page.getByText(iniciativaBase.nombre, { exact: true })).toBeVisible();
});
