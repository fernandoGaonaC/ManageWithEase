import { test, expect } from '@playwright/test';
import { mockTalentos } from './talentos-fixtures';

async function fillValidForm(page: import('@playwright/test').Page) {
  await page.getByLabel('Usuario').fill(' aperez ');
  await page.getByLabel('Nombre').fill('  José Rivera  ');
  await page.getByLabel('Empresa').fill('  Acme Labs  ');
  await page.getByRole('combobox', { name: 'Cargo' }).focus();
  await page.getByRole('combobox', { name: 'Cargo' }).press('Enter');
  await page.getByRole('option', { name: 'Desarrolladora' }).click();
  await page.getByRole('combobox', { name: 'Rol' }).focus();
  await page.getByRole('combobox', { name: 'Rol' }).press('Enter');
  await page.getByRole('option', { name: 'Backend' }).click();
  await page.getByLabel('Celular').fill('5551234567');
}

test('crea talento con valores recortados y actualiza la tabla', async ({ page }) => {
  const { talentos, requests } = await mockTalentos(page);
  await page.goto('/talentos');
  await page.getByRole('button', { name: 'Nuevo talento' }).click();
  await fillValidForm(page);
  await page.getByRole('button', { name: 'Guardar' }).click();

  await expect(page.getByRole('heading', { name: 'Nuevo talento' })).toHaveCount(0);
  await expect(page.getByText('Talento creado correctamente.')).toBeVisible();
  await expect(page.getByText('José Rivera', { exact: true })).toBeVisible();
  expect(
    requests.some(
      (request) => request.method === 'POST' && request.pathname.endsWith('/api/talentos/'),
    ),
  ).toBe(true);
  expect(talentos).toContainEqual(
    expect.objectContaining({
      usuario: 'aperez',
      nombre: 'José Rivera',
      empresa: 'Acme Labs',
      celular: '5551234567',
    }),
  );
});

test('muestra el error de guardado y mantiene abierto el diálogo', async ({ page }) => {
  await mockTalentos(page, { createStatus: 500 });
  await page.goto('/talentos');
  await page.getByRole('button', { name: 'Nuevo talento' }).click();
  await fillValidForm(page);
  await page.getByRole('button', { name: 'Guardar' }).click();

  await expect(page.getByRole('heading', { name: 'Nuevo talento' })).toBeVisible();
  await expect(page.getByRole('alert')).toContainText(
    'No se pudo guardar el talento. Intenta nuevamente.',
  );
  await expect(page.getByRole('button', { name: 'Guardar' })).toBeEnabled();
});
