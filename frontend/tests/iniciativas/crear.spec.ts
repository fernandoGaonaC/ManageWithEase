import { test, expect } from '@playwright/test';
import { mockIniciativas } from './iniciativas-fixtures';

async function fillValidForm(page: import('@playwright/test').Page) {
  await page.getByLabel('ID Planview').fill('503');
  await page.getByLabel('Nombre').fill('Nueva iniciativa E2E');

  await page.getByRole('combobox', { name: 'Estado' }).click();
  await page.getByRole('option', { name: 'Nueva' }).click();
  await page.getByRole('combobox', { name: 'Célula' }).click();
  await page.getByRole('option', { name: 'Célula Norte (#3)' }).click();
  await page.getByRole('combobox', { name: 'Lider' }).click();
  await page.getByRole('option', { name: 'Ana Pérez (ana)' }).click();

  await page.getByLabel('Personas').fill('3');
  await page.getByLabel('Capacidad').fill('4');
  await page.getByLabel('Fecha inicio').fill('6/15/2026');
  await page.getByLabel('Fecha fin').fill('11/30/2026');
  await page.getByLabel('Descripción').fill('Descripción de la iniciativa');
  await page.getByLabel('Seguimiento').fill('Seguimiento inicial');
}

test('crea una iniciativa válida y actualiza la tabla', async ({ page }) => {
  const { iniciativas, requests } = await mockIniciativas(page);
  await page.goto('/iniciativas');
  await page.getByRole('button', { name: /Nueva iniciativa/ }).click();
  await fillValidForm(page);
  await page.getByRole('button', { name: 'Guardar' }).click();

  await expect(page.getByRole('heading', { name: 'Nueva iniciativa' })).toHaveCount(0);
  await expect(page.getByText('Iniciativa creada correctamente.')).toBeVisible();
  await expect(page.getByText('Nueva iniciativa E2E', { exact: true })).toBeVisible();
  const createRequest = requests.find((request) => request.method === 'POST');
  expect(createRequest).toBeDefined();
  expect(iniciativas).toHaveLength(3);
  expect(iniciativas[2].fecha_inicio).toBe('2026-06-15');
  expect(iniciativas[2].fecha_fin).toBe('2026-11-30');
});

test('mantiene el diálogo abierto y notifica el error del POST', async ({ page }) => {
  await mockIniciativas(page, { createStatus: 500 });
  await page.goto('/iniciativas');
  await page.getByRole('button', { name: /Nueva iniciativa/ }).click();
  await fillValidForm(page);
  await page.getByRole('button', { name: 'Guardar' }).click();

  await expect(page.getByRole('heading', { name: 'Nueva iniciativa' })).toBeVisible();
  await expect(
    page.getByText('No se pudo guardar la iniciativa. Intenta nuevamente.'),
  ).toBeVisible();
  await expect(page.getByRole('button', { name: 'Guardar' })).toBeEnabled();
});
