import { test, expect } from '@playwright/test';
import { mockHomeApis } from './home-fixtures';

for (const viewport of [
  { name: 'móvil', width: 375, height: 667, columns: 1 },
  { name: 'tablet', width: 768, height: 1024, columns: 2 },
  { name: 'escritorio', width: 1440, height: 900, columns: 3 },
]) {
  test(`mantiene el layout en viewport ${viewport.name}`, async ({ page }) => {
    await page.setViewportSize({ width: viewport.width, height: viewport.height });
    await mockHomeApis(page);
    await page.goto('/home');
    await expect(page.getByRole('heading', { name: 'Inicio' })).toBeVisible();
    await expect(page.getByText('Talentos con mayor ocupación')).toBeVisible();

    const cards = page.locator('app-kpi-card');
    await expect(cards).toHaveCount(2);
    const cardBoxes = await cards.evaluateAll((elements) =>
      elements.map((element) => element.getBoundingClientRect().top),
    );
    const distinctRows = new Set(cardBoxes.map((top) => Math.round(top))).size;
    if (viewport.columns === 1) {
      expect(distinctRows).toBe(2);
    } else {
      expect(distinctRows).toBe(1);
    }

    const overflow = await page.evaluate(
      () => document.documentElement.scrollWidth > document.documentElement.clientWidth,
    );
    expect(overflow).toBe(false);
  });
}
