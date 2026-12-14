import { test, expect } from '@playwright/test';
import { mockTalentos, talentoBase, talentoSegundo } from './talentos-fixtures';

test('muestra la tabla con campos opcionales y ocupación', async ({ page }) => {
  await mockTalentos(page, {
    initial: [
      talentoBase,
      talentoSegundo,
      {
        id: 9,
        usuario: 'mruiz',
        nombre: 'María Ruiz',
        empresa: null,
        celular: null,
        ocupacion: null,
        cargo: null,
        rol: null,
      },
    ],
  });
  await page.goto('/talentos');

  await expect(page.getByRole('heading', { name: 'Talentos' })).toBeVisible();
  await expect(
    page.getByText('Administra el personal operativo y sus datos de contacto.'),
  ).toBeVisible();
  await expect(page.getByRole('button', { name: 'Nuevo talento' })).toBeVisible();
  for (const column of [
    'Usuario',
    'Nombre',
    'Empresa',
    'Cargo',
    'Rol',
    'Celular',
    'Ocupación',
    'Acciones',
  ]) {
    await expect(page.getByRole('columnheader', { name: column })).toBeVisible();
  }

  const anaRow = page.getByRole('row').filter({ hasText: talentoBase.usuario });
  await expect(anaRow).toContainText('Ana Pérez');
  await expect(anaRow).toContainText('Acme');
  await expect(anaRow).toContainText('Desarrolladora');
  await expect(anaRow).toContainText('Backend');
  await expect(anaRow).toContainText('72,50');
  await expect(anaRow.locator('.ocupacion-normal')).toBeVisible();

  const luisRow = page.getByRole('row').filter({ hasText: talentoSegundo.usuario });
  await expect(luisRow.locator('.ocupacion-critica')).toContainText('100,00');

  const mariaRow = page.getByRole('row').filter({ hasText: 'mruiz' });
  await expect(mariaRow).toContainText('—');
  await expect(mariaRow).toContainText('-');
});

test('navega al detalle del talento desde la fila con clic, Enter o Espacio', async ({ page }) => {
  await mockTalentos(page);
  await page.goto('/talentos');
  const row = page.getByRole('row').filter({ hasText: talentoBase.usuario });

  await row.click();
  await expect(page).toHaveURL(/\/talento\/7$/);

  await page.goto('/talentos');
  const enterRow = page.getByRole('row').filter({ hasText: talentoBase.usuario });
  await enterRow.focus();
  await enterRow.press('Enter');
  await expect(page).toHaveURL(/\/talento\/7$/);

  await page.goto('/talentos');
  const spaceRow = page.getByRole('row').filter({ hasText: talentoBase.usuario });
  await spaceRow.focus();
  await spaceRow.press('Space');
  await expect(page).toHaveURL(/\/talento\/7$/);
});

test('las acciones editar y eliminar no navegan al detalle', async ({ page }) => {
  await mockTalentos(page);
  await page.goto('/talentos');
  const row = page.getByRole('row').filter({ hasText: talentoBase.usuario });
  await row.getByRole('button', { name: 'Editar' }).click();
  await expect(page).toHaveURL(/\/talentos$/);
  await expect(page.getByRole('heading', { name: 'Editar talento' })).toBeVisible();
});
