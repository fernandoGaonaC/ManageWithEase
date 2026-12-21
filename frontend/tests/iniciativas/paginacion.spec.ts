import { test, expect } from '@playwright/test';
import { IniciativaData, iniciativaBase, mockIniciativas } from './iniciativas-fixtures';

function iniciativas(count: number): IniciativaData[] {
  return Array.from({ length: count }, (_, index) => ({
    ...iniciativaBase,
    id: index + 1,
    id_planview: 500 + index + 1,
    nombre: `Iniciativa ${index + 1}`,
  }));
}

test('cambia de página y tamaño de página', async ({ page }) => {
  const { requests } = await mockIniciativas(page, { initial: iniciativas(25) });
  await page.goto('/iniciativas');
  await expect(page.getByText('Iniciativa 1', { exact: true })).toBeVisible();

  await page.getByRole('button', { name: 'Next page' }).click();
  await expect(page.getByText('Iniciativa 11', { exact: true })).toBeVisible();
  await expect(page.getByText('Iniciativa 1', { exact: true })).toHaveCount(0);
  expect(
    requests.some(
      (request) =>
        request.pathname.endsWith('/paginado') &&
        request.searchParams.get('page') === '1' &&
        request.searchParams.get('size') === '10',
    ),
  ).toBe(true);

  const pageSize = page.getByRole('combobox', { name: 'Items per page:' });
  await pageSize.focus();
  await pageSize.press('Enter');
  await page.getByRole('option', { name: '5', exact: true }).click();
  await expect(page.getByText('Iniciativa 1', { exact: true })).toBeVisible();
  expect(
    requests.some(
      (request) =>
        request.pathname.endsWith('/paginado') &&
        request.searchParams.get('page') === '0' &&
        request.searchParams.get('size') === '5',
    ),
  ).toBe(true);
});

test('recupera la página anterior cuando la última queda vacía', async ({ page }) => {
  const calls: number[] = [];
  await page.route('**/api/celula/', async (route) => {
    await route.fulfill({ contentType: 'application/json', body: '[]' });
  });
  await page.route('**/api/talentos/', async (route) => {
    await route.fulfill({ contentType: 'application/json', body: '[]' });
  });
  await page.route('**/api/iniciativa**', async (route) => {
    const url = new URL(route.request().url());
    if (url.pathname.endsWith('/paginado')) {
      const pageIndex = Number(url.searchParams.get('page') ?? 0);
      calls.push(pageIndex);
      await route.fulfill({
        contentType: 'application/json',
        body: JSON.stringify({
          content: pageIndex === 0 ? [iniciativaBase] : [],
          totalElements: 11,
          totalPages: 2,
          number: pageIndex,
          size: 10,
          first: pageIndex === 0,
          last: pageIndex === 1,
        }),
      });
    } else {
      await route.fulfill({
        contentType: 'application/json',
        body: JSON.stringify([iniciativaBase]),
      });
    }
  });

  await page.goto('/iniciativas');
  await page.getByRole('button', { name: 'Next page' }).click();
  await expect(page.getByText(iniciativaBase.nombre, { exact: true })).toBeVisible();
  await expect.poll(() => calls).toEqual([0, 1, 0]);
});
