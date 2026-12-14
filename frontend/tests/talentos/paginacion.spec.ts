import { test, expect } from '@playwright/test';
import { mockTalentos, TalentoData, talentoBase } from './talentos-fixtures';

function talentos(count: number): TalentoData[] {
  return Array.from({ length: count }, (_, index) => ({
    ...talentoBase,
    id: index + 1,
    usuario: `user${index + 1}`,
    nombre: `Talento ${index + 1}`,
  }));
}

test('cambia de página y tamaño de página', async ({ page }) => {
  const { requests } = await mockTalentos(page, { initial: talentos(25) });
  await page.goto('/talentos');
  await expect(page.getByText('Talento 1', { exact: true })).toBeVisible();

  await page.getByRole('button', { name: 'Next page' }).click();
  await expect(page.getByText('Talento 11', { exact: true })).toBeVisible();
  await expect(page.getByText('Talento 1', { exact: true })).toHaveCount(0);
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
  await expect(page.getByText('Talento 1', { exact: true })).toBeVisible();
  expect(
    requests.some(
      (request) =>
        request.pathname.endsWith('/paginado') &&
        request.searchParams.get('page') === '0' &&
        request.searchParams.get('size') === '5',
    ),
  ).toBe(true);
});

test('recupera la página anterior cuando la posterior queda vacía', async ({ page }) => {
  const calls: number[] = [];
  await page.route('**/api/talentos**', async (route) => {
    const url = new URL(route.request().url());
    if (url.pathname.endsWith('/paginado')) {
      const pageIndex = Number(url.searchParams.get('page') ?? 0);
      calls.push(pageIndex);
      await route.fulfill({
        contentType: 'application/json',
        body: JSON.stringify({
          content: pageIndex === 0 ? [talentoBase] : [],
          totalElements: 11,
          totalPages: 2,
          number: pageIndex,
          size: 10,
          first: pageIndex === 0,
          last: pageIndex === 1,
        }),
      });
      return;
    }
    if (url.pathname.endsWith('/rol')) {
      await route.fulfill({ contentType: 'application/json', body: '[]' });
      return;
    }
    if (url.pathname.endsWith('/cargo')) {
      await route.fulfill({ contentType: 'application/json', body: '[]' });
      return;
    }
    await route.fulfill({ contentType: 'application/json', body: JSON.stringify([talentoBase]) });
  });
  await page.route('**/api/kpi/ocupacion-empresa', async (route) => {
    await route.fulfill({
      contentType: 'application/json',
      body: JSON.stringify({ promedioGeneral: 0, empresas: [] }),
    });
  });

  await page.goto('/talentos');
  await page.getByRole('button', { name: 'Next page' }).click();
  await expect(page.getByText(talentoBase.nombre, { exact: true })).toBeVisible();
  await expect.poll(() => calls).toEqual([0, 1, 0]);
});
