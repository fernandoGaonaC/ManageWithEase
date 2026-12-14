import { test, expect } from '@playwright/test';
import { mockHomeApis } from './home-fixtures';

test('muestra la tabla y normaliza cargos, roles y ocupaciones', async ({ page }) => {
  await mockHomeApis(page);
  await page.goto('/home');
  await expect(page.getByText('Talentos con mayor ocupación')).toBeVisible();
  await expect(page.getByText('Colaboradores con mayor carga asignada')).toBeVisible();
  await expect(page.getByRole('columnheader', { name: '#' })).toBeVisible();
  await expect(page.getByRole('columnheader', { name: 'Usuario' })).toBeVisible();
  await expect(page.getByRole('columnheader', { name: 'Cargo' })).toBeVisible();
  await expect(page.getByRole('columnheader', { name: 'Rol' })).toBeVisible();
  await expect(page.getByRole('columnheader', { name: 'Ocupación' })).toBeVisible();
  await expect(page.getByText('ana', { exact: true })).toBeVisible();
  await expect(page.getByText('100%')).toBeVisible();
  await expect(page.getByText('85%')).toBeVisible();
  await expect(page.getByText('79%')).toBeVisible();

  const row = page.getByRole('row').filter({ hasText: 'luis' });
  await expect(row.getByText('—')).toHaveCount(2);
  await expect(row.locator('.bg-danger')).toHaveCount(0);
  await expect(row.locator('.bg-warning')).toHaveCount(1);
});
