import { test, expect } from '@playwright/test';
import { mockTalentos } from './talentos-fixtures';

test('carga opciones y valida campos requeridos y límites', async ({ page }) => {
  const { requests } = await mockTalentos(page);
  await page.goto('/talentos');
  await page.getByRole('button', { name: 'Nuevo talento' }).click();

  await expect(page.getByRole('heading', { name: 'Nuevo talento' })).toBeVisible();
  for (const label of ['Usuario', 'Nombre', 'Empresa', 'Cargo', 'Rol', 'Celular']) {
    await expect(page.getByLabel(label)).toBeVisible();
  }
  await page.getByRole('combobox', { name: 'Cargo' }).click();
  await expect(page.getByRole('option', { name: 'Desarrolladora' })).toBeVisible();
  await page.keyboard.press('Escape');
  await page.getByRole('combobox', { name: 'Rol' }).click();
  await expect(page.getByRole('option', { name: 'Backend' })).toBeVisible();
  await page.keyboard.press('Escape');
  expect(requests.some((request) => request.pathname.endsWith('/cargo'))).toBe(true);
  expect(requests.some((request) => request.pathname.endsWith('/rol'))).toBe(true);

  const save = page.getByRole('button', { name: 'Guardar' });
  await expect(save).toBeDisabled();
  for (const label of ['Nombre', 'Empresa', 'Celular']) {
    const field = page.getByLabel(label);
    await field.fill('valor');
    await field.fill('');
    await field.press('Tab');
  }
  await expect(page.getByText('El usuario es obligatorio.')).toBeVisible();
  await expect(page.getByText('El nombre es obligatorio.')).toBeVisible();
  await expect(page.getByText('La empresa es obligatoria.')).toBeVisible();
  await expect(page.getByText('El celular es obligatorio.')).toBeVisible();

  const user = page.getByLabel('Usuario');
  const phone = page.getByLabel('Celular');
  await user.fill('abcdefghijk');
  await phone.fill('1234567890123');
  await expect(user).toHaveAttribute('maxlength', '8');
  await expect(phone).toHaveAttribute('maxlength', '10');
  await expect(user).toHaveValue('abcdefgh');
  await expect(phone).toHaveValue('1234567890');
  await expect(save).toBeDisabled();
  expect(requests.filter((request) => request.method === 'POST')).toHaveLength(0);
});
