import { test, expect } from '@playwright/test';
import { iniciativaBase, mockIniciativas } from './iniciativas-fixtures';

test('precarga la iniciativa y guarda los cambios', async ({ page }) => {
  const { iniciativas, requests } = await mockIniciativas(page);
  await page.goto('/iniciativas');
  const row = page.getByRole('row').filter({ hasText: iniciativaBase.nombre });
  await row.getByRole('button', { name: 'Editar' }).click();

  await expect(page.getByRole('heading', { name: 'Editar iniciativa' })).toBeVisible();
  await expect(page.getByLabel('ID Planview')).toHaveValue('501');
  await expect(page.getByLabel('ID Planview')).toBeDisabled();
  await expect(page.getByLabel('Nombre')).toHaveValue(iniciativaBase.nombre);
  await expect(page.getByLabel('Fecha inicio')).toHaveValue('15/1/2026');

  await page.getByLabel('Nombre').fill('Iniciativa editada');
  await page.getByRole('button', { name: 'Guardar' }).click();
  await expect(page.getByRole('heading', { name: 'Editar iniciativa' })).toHaveCount(0);
  await expect(page.getByText('Iniciativa actualizada correctamente.')).toBeVisible();
  await expect(page.getByText('Iniciativa editada', { exact: true })).toBeVisible();
  expect(
    requests.some((request) => request.method === 'PUT' && request.pathname.endsWith('/501')),
  ).toBe(true);
  expect(iniciativas[0].nombre).toBe('Iniciativa editada');
});

test('cancelar edición no envía cambios', async ({ page }) => {
  const { requests } = await mockIniciativas(page);
  await page.goto('/iniciativas');
  const row = page.getByRole('row').filter({ hasText: iniciativaBase.nombre });
  await row.getByRole('button', { name: 'Editar' }).click();
  await page.getByLabel('Nombre').fill('Cambio descartado');
  await page.getByRole('button', { name: 'Cancelar' }).click();

  await expect(page.getByRole('heading', { name: 'Editar iniciativa' })).toHaveCount(0);
  await expect(page.getByText(iniciativaBase.nombre, { exact: true })).toBeVisible();
  expect(requests.filter((request) => request.method === 'PUT')).toHaveLength(0);
});
