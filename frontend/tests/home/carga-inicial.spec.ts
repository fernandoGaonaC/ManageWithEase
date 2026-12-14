import { test, expect } from '@playwright/test';
import { mockHomeApis } from './home-fixtures';

test('redirige la raíz al home y conserva su estructura', async ({ page }) => {
  await mockHomeApis(page);
  await page.goto('/');
  await expect(page).toHaveURL(/\/home$/);
  await expect(page.getByRole('heading', { name: 'Inicio' })).toBeVisible();
  await expect(page.getByText(/Bienvenido a ManageWithEase/)).toBeVisible();
  await expect(page.getByText('Talentos con mayor ocupación')).toBeVisible();

  await page.reload();
  await expect(page).toHaveURL(/\/home$/);
  await expect(page.getByRole('heading', { name: 'Inicio' })).toBeVisible();
  await expect(page.getByText('Talentos con mayor ocupación')).toHaveCount(1);
});
