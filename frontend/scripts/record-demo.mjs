import { chromium } from '@playwright/test';
import { copyFile, mkdir, rm } from 'node:fs/promises';
import { dirname, resolve } from 'node:path';

const baseUrl = process.env.DEMO_BASE_URL || 'http://127.0.0.1:5173';
const output = resolve('../docs/demo.webm');
const videoDir = resolve('.demo-video');

await rm(videoDir, { recursive: true, force: true });
await mkdir(videoDir, { recursive: true });

const browser = await chromium.launch({ channel: 'chromium' });
const context = await browser.newContext({
  viewport: { width: 1280, height: 720 },
  recordVideo: { dir: videoDir, size: { width: 1280, height: 720 } },
});
const page = await context.newPage();

await page.goto(`${baseUrl}/login`);
await page.waitForTimeout(1800);
await page.getByPlaceholder('请输入用户名').fill('demo');
await page.getByPlaceholder('请输入密码').fill('只读演示，不提交');
await page.waitForTimeout(1500);

await page.evaluate(() => {
  localStorage.setItem('token', 'recording-only-demo-token');
  localStorage.setItem('user', JSON.stringify({
    id: 0,
    username: 'demo',
    nickname: '演示用户',
    gender: 0,
    role: 0,
    status: 1,
  }));
});
await page.goto(`${baseUrl}/dashboard`);
await page.waitForTimeout(2200);
await page.getByRole('button', { name: /开始 AI 问诊/ }).click();
await page.waitForTimeout(2200);

const video = page.video();
await context.close();
await browser.close();

if (!video) {
  throw new Error('Playwright did not create a video');
}
await mkdir(dirname(output), { recursive: true });
await copyFile(await video.path(), output);
await rm(videoDir, { recursive: true, force: true });
console.log(`Demo video saved to ${output}`);
