import { test, expect } from '@playwright/test';
import { iniciativaBase, mockIniciativas } from './iniciativas-fixtures';

test('muestra la tabla, relaciones, fechas y resumen por estado', async ({ page }) => {
  await mockIniciativas(page);
  await page.goto('/iniciativas');

  await expect(page.getByRole('heading', { name: 'Iniciativas' })).toBeVisible();
  await expect(
    page.getByText('Planifica y haz seguimiento a las iniciativas operativas.'),
  ).toBeVisible();
  await expect(page.getByRole('button', { name: /Nueva iniciativa/ })).toBeVisible();

  for (const column of [
    'ID',
    'Nombre',
    'Estado',
    'Avance',
    'Célula',
    'Líder',
    'Inicio',
    'Fin',
    'Acciones',
  ]) {
    await expect(page.getByRole('columnheader', { name: column })).toBeVisible();
  }
  const row = page.getByRole('row').filter({ hasText: iniciativaBase.nombre });
  await expect(row).toContainText('501');
  await expect(row).toContainText('En progreso');
  await expect(row).toContainText(/62,50\s*%/);
  await expect(row).toContainText('Célula Norte');
  await expect(row).toContainText('Ana Pérez');
  await expect(row).toContainText('15/01/2026');
  await expect(row).toContainText('30/06/2026');

  await expect(page.getByText('Iniciativas por estado')).toBeVisible();
  await expect(page.locator('app-iniciativa-chart')).toContainText('En progreso');
  await expect(page.locator('app-iniciativa-chart')).toContainText('Nueva');
});

test('resuelve relaciones faltantes mediante su identificador', async ({ page }) => {
  await mockIniciativas(page, {
    initial: [{ ...iniciativaBase, id_celula: 99, id_talento: 98 }],
  });
  await page.goto('/iniciativas');
  const row = page.getByRole('row').filter({ hasText: iniciativaBase.nombre });
  await expect(row).toContainText('Célula #99');
  await expect(row).toContainText('Talento #98');
});

test('abre el detalle desde la fila con clic, Enter o Espacio', async ({ page }) => {
  await mockIniciativas(page);
  await page.goto('/iniciativas');
  const row = page.getByRole('row').filter({ hasText: iniciativaBase.nombre });

  await row.click();
  await expect(page).toHaveURL(/\/iniciativas\/501$/);

  await page.goto('/iniciativas');
  const keyboardRow = page.getByRole('row').filter({ hasText: iniciativaBase.nombre });
  await keyboardRow.focus();
  await keyboardRow.press('Enter');
  await expect(page).toHaveURL(/\/iniciativas\/501$/);

  await page.goto('/iniciativas');
  const spaceRow = page.getByRole('row').filter({ hasText: iniciativaBase.nombre });
  await spaceRow.focus();
  await spaceRow.press('Space');
  await expect(page).toHaveURL(/\/iniciativas\/501$/);
});

test('las acciones de fila no disparan la navegación al detalle', async ({ page }) => {
  await mockIniciativas(page);
  await page.goto('/iniciativas');
  const row = page.getByRole('row').filter({ hasText: iniciativaBase.nombre });
  await row.getByRole('button', { name: 'Editar' }).click();
  await expect(page).toHaveURL(/\/iniciativas$/);
  await expect(page.getByRole('heading', { name: 'Editar iniciativa' })).toBeVisible();
});
