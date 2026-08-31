import { expect, test } from '@playwright/test';

test('shows the login page and medical safety boundary', async ({ page }) => {
  await page.goto('/login');
  await expect(page.getByRole('heading', { name: '欢迎回来' })).toBeVisible();
  await expect(page.getByText('技术演示，不用于真实诊疗')).toBeVisible();
});

test('renders the dashboard with mocked, non-sensitive data', async ({ page }) => {
  await page.route('**/api/medical/hot', route => route.fulfill({
    contentType: 'application/json',
    body: JSON.stringify({ code: 200, message: 'success', data: [] }),
  }));
  await page.route('**/api/medical/consultation/list**', route => route.fulfill({
    contentType: 'application/json',
    body: JSON.stringify({ code: 200, message: 'success', data: { records: [], total: 0 } }),
  }));
  await page.addInitScript(() => {
    localStorage.setItem('token', 'e2e-non-secret-token');
    localStorage.setItem('user', JSON.stringify({ id: 1, username: 'demo', nickname: '演示用户', role: 0 }));
  });

  await page.goto('/dashboard');
  await expect(page.getByRole('heading', { name: '工作台' })).toBeVisible();
  await expect(page.getByText('欢迎回来，演示用户')).toBeVisible();
  await expect(page.getByText(/AI 问诊仅供参考/)).toBeVisible();
});
