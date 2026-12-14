import { test, expect } from '@playwright/test';
import { mockTalentos, talentoBase } from './talentos-fixtures';

test('precarga los datos, bloquea usuario y guarda cambios', async ({ page }) => {
  const { talentos, requests } = await mockTalentos(page);
  await page.goto('/talentos');
  const row = page.getByRole('row').filter({ hasText: talentoBase.usuario });
  await row.getByRole('button', { name: 'Editar' }).click();

  await expect(page.getByRole('heading', { name: 'Editar talento' })).toBeVisible();
  await expect(page.getByLabel('Usuario')).toHaveValue(talentoBase.usuario);
  await expect(page.getByLabel('Usuario')).toBeDisabled();
  await expect(page.getByLabel('Nombre')).toHaveValue(talentoBase.nombre);
  await expect(page.getByLabel('Empresa')).toHaveValue(talentoBase.empresa ?? '');
  await expect(page.getByLabel('Celular')).toHaveValue(talentoBase.celular ?? '');

  await page.getByLabel('Nombre').fill('Ana Pérez Actualizada');
  await page.getByRole('button', { name: 'Guardar' }).click();
  await expect(page.getByRole('heading', { name: 'Editar talento' })).toHaveCount(0);
  await expect(page.getByText('Talento actualizado correctamente.')).toBeVisible();
  await expect(page.getByText('Ana Pérez Actualizada', { exact: true })).toBeVisible();
  expect(
    requests.some((request) => request.method === 'PUT' && request.pathname.endsWith('/7')),
  ).toBe(true);
  expect(talentos[0].nombre).toBe('Ana Pérez Actualizada');
});

test('cancelar la edición no envía cambios', async ({ page }) => {
  const { requests } = await mockTalentos(page);
  await page.goto('/talentos');
  const row = page.getByRole('row').filter({ hasText: talentoBase.usuario });
  await row.getByRole('button', { name: 'Editar' }).click();
  await page.getByLabel('Nombre').fill('Cambio descartado');
  await page.getByRole('button', { name: 'Cancelar' }).click();

  await expect(page.getByRole('heading', { name: 'Editar talento' })).toHaveCount(0);
  await expect(page.getByText(talentoBase.nombre, { exact: true })).toBeVisible();
  expect(requests.filter((request) => request.method === 'PUT')).toHaveLength(0);
});
