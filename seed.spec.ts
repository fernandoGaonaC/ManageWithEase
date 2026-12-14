import { test, expect } from '@playwright/test';

test('seed', async ({ page }) => {
  await page.goto('http://localhost:4200/home');
  await expect(page).toHaveURL(/\/home$/);
});
