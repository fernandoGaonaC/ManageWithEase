import { test, expect } from '@playwright/test';
import { mockIniciativas } from './iniciativas-fixtures';

test('valida campos requeridos y límites antes de crear', async ({ page }) => {
  const { requests } = await mockIniciativas(page);
  await page.goto('/iniciativas');
  await page.getByRole('button', { name: /Nueva iniciativa/ }).click();
  await expect(page.getByRole('heading', { name: 'Nueva iniciativa' })).toBeVisible();
  await expect(page.getByLabel('ID Planview')).toBeVisible();
  await expect(page.getByLabel('Nombre')).toBeVisible();
  await expect(page.getByLabel('Estado')).toBeVisible();
  await expect(page.getByLabel('Célula')).toBeVisible();
  await expect(page.getByLabel('Lider')).toBeVisible();
  await expect(page.getByLabel('Personas')).toBeVisible();
  await expect(page.getByLabel('Capacidad')).toBeVisible();
  await expect(page.getByLabel('Fecha inicio')).toBeVisible();
  await expect(page.getByLabel('Fecha fin')).toBeVisible();
  await expect(page.getByLabel('Descripción')).toBeVisible();
  await expect(page.getByLabel('Seguimiento')).toBeVisible();

  await page.getByRole('button', { name: 'Guardar' }).click();
  await expect(page.getByLabel('ID Planview')).toHaveAttribute('aria-invalid', 'true');
  await expect(page.getByText('El nombre es obligatorio.')).toBeVisible();
  await expect(page.getByText('La fecha de inicio es obligatoria.')).toBeVisible();
  expect(requests.filter((request) => request.method === 'POST')).toHaveLength(0);

  await page.getByLabel('ID Planview').fill('0');
  await page.getByLabel('Nombre').fill('x'.repeat(121));
  await page.getByLabel('Personas').fill('0');
  await page.getByLabel('Capacidad').fill('0');
  await page.getByRole('button', { name: 'Guardar' }).click();
  await expect(page.getByText('El nombre es obligatorio.')).toHaveCount(0);
  await expect(page.getByLabel('ID Planview')).toHaveAttribute('aria-invalid', 'true');
  await expect(page.getByLabel('Nombre')).toHaveAttribute('aria-invalid', 'true');
  await expect(page.getByLabel('Personas')).toHaveAttribute('aria-invalid', 'true');
  await expect(page.getByLabel('Capacidad')).toHaveAttribute('aria-invalid', 'true');
  expect(requests.filter((request) => request.method === 'POST')).toHaveLength(0);
});
