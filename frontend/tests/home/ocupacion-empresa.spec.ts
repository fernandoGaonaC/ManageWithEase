import { test, expect } from '@playwright/test';
import { mockHomeApis } from './home-fixtures';

test('oculta la carga al responder ocupación por empresa', async ({ page }) => {
  await mockHomeApis(page);
  await page.goto('/home');
  await expect(page.getByText('Cargando ocupación por empresa.')).toBeHidden();
  await expect(
    page.getByText('No se pudo cargar la ocupación de talento por empresa.'),
  ).toBeHidden();
});

test('muestra el error de ocupación por empresa', async ({ page }) => {
  await mockHomeApis(page, { ocupacionStatus: 500 });
  await page.goto('/home');
  await expect(
    page.getByText('No se pudo cargar la ocupación de talento por empresa.'),
  ).toBeVisible();
  await expect(page.getByText('Talentos con mayor ocupación')).toBeVisible();
});
