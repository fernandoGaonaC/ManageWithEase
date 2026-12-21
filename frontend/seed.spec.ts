import { test, expect } from '@playwright/test';

test('seed del home', async ({ page }) => {
  await page.goto('/home');
  await expect(page).toHaveURL(/\/home$/);
});
