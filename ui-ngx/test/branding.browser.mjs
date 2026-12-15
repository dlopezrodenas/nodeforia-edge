// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
import assert from 'node:assert/strict';
import { readFile } from 'node:fs/promises';
import { createRequire } from 'node:module';
import { extname, resolve, sep } from 'node:path';
import { test } from 'node:test';

const { chromium } = createRequire(import.meta.url)('playwright');
const bundle = resolve(process.env.BRANDING_BUNDLE ?? 'target/generated-resources/public');
const origin = 'http://edge.test';
const endpoint = '/api/noauth/uiSettings/branding';
const localMark = 'assets/nodeforia-mark.svg';
const contentTypes = {
  '.html': 'text/html',
  '.js': 'application/javascript',
  '.css': 'text/css',
  '.json': 'application/json',
  '.svg': 'image/svg+xml',
  '.ico': 'image/x-icon'
};
const tenantId = { entityType: 'TENANT', id: '98b18475-d06e-4ac4-aade-074547a14864' };
const userId = { entityType: 'USER', id: 'bee97f66-65f7-49b3-b858-eeff18210771' };
const user = { id: userId, tenantId, email: 'test@edge.test', authority: 'TENANT_ADMIN', additionalInfo: { lang: 'en_US' } };
const epoch = Math.floor(Date.now() / 1000);
const jwtPart = value => Buffer.from(JSON.stringify(value)).toString('base64url');
const token = `${jwtPart({ alg: 'none' })}.${jwtPart({
  sub: user.email, userId: userId.id, tenantId: tenantId.id, scopes: [user.authority], iat: epoch, exp: epoch + 3600
})}.fixture`;
const cases = [
  {
    name: 'configured',
    payload: {
      platformName: 'Factory A', htmlTitle: 'Factory A Console',
      assets: { logoMain: '/assets/factory-a.svg', favicon: '/assets/factory-a.ico' },
      externalUrls: { mainWeb: 'https://factory.example/' }
    },
    expected: { name: 'Factory A', title: 'Factory A Console', logo: '/assets/factory-a.svg', icon: '/assets/factory-a.ico' }
  },
  {
    name: 'partial and invalid',
    payload: { platformName: 'Factory B', htmlTitle: '   ', assets: { logoMain: '/assets/factory-b.svg', favicon: '//invalid.test/icon' } },
    expected: { name: 'Factory B', title: 'NodeForIA', logo: '/assets/factory-b.svg', icon: localMark }
  },
  {
    name: 'no configuration',
    payload: null,
    expected: { name: 'NodeForIA', title: 'NodeForIA', logo: localMark, icon: localMark }
  },
  {
    name: 'branding endpoint unavailable',
    expected: { name: 'NodeForIA', title: 'NodeForIA', logo: localMark, icon: localMark }
  }
];

async function serveBundle(route, path, navigation) {
  const file = resolve(bundle, `.${navigation ? '/index.html' : path}`);
  assert.ok(file.startsWith(bundle + sep));
  try {
    const body = await readFile(file);
    await route.fulfill({ contentType: contentTypes[extname(file)] ?? 'application/octet-stream', body });
  } catch (error) {
    if (error.code !== 'ENOENT') {
      throw error;
    }
    await route.fulfill({ status: 404 });
  }
}

async function expectBrand(page, logoSelector, expected) {
  try {
    await page.waitForFunction(({ logoSelector, expected }) => {
      const logo = document.querySelector(logoSelector);
      const icon = document.querySelector('link[rel="icon"]');
      return logo?.getAttribute('src') === expected.logo && logo.complete && logo.naturalWidth > 0 &&
        logo.alt === `${expected.name} logo` &&
        icon?.getAttribute('href') === expected.icon &&
        (document.title === expected.title || document.title.startsWith(`${expected.title} | `));
    }, { logoSelector, expected }, { timeout: 15_000 });
  } catch (error) {
    const actual = await page.evaluate(selector => ({
      logo: document.querySelector(selector)?.getAttribute('src'),
      alt: document.querySelector(selector)?.getAttribute('alt'),
      favicon: document.querySelector('link[rel="icon"]')?.getAttribute('href'),
      title: document.title
    }), logoSelector);
    throw new Error(`Unexpected brand on ${new URL(page.url()).pathname}: ${JSON.stringify(actual)}`, { cause: error });
  }
}

test('one production bundle keeps login, header, home, title and icon in sync', async t => {
  const browser = await chromium.launch({ executablePath: process.env.CHROMIUM_PATH });
  t.after(() => browser.close());

  for (const { name, payload, expected } of cases) {
    await t.test(name, async t => {
      const context = await browser.newContext({ viewport: { width: 1440, height: 900 }, locale: 'en-US', serviceWorkers: 'block' });
      t.after(() => context.close());
      let brandingRequests = 0;
      await context.route('**/*', async route => {
        const request = route.request();
        const url = new URL(request.url());
        if (url.origin !== origin) {
          return route.abort();
        }
        const path = url.pathname;
        if (path === endpoint) {
          brandingRequests++;
          return payload === undefined ? route.abort('failed') : route.fulfill({
            contentType: 'application/json', body: JSON.stringify(payload)
          });
        }
        if (path === '/api/auth/login') {
          return route.fulfill({ json: { token, refreshToken: token } });
        }
        if (path === `/api/user/${userId.id}`) {
          return route.fulfill({ json: user });
        }
        if (path === '/api/system/params' || path === '/api/edge/settings') {
          return route.fulfill({ json: {} });
        }
        if (path === '/api/dashboard/home') {
          return route.fulfill({ contentType: 'application/json', body: 'null' });
        }
        if (path.startsWith('/api/')) {
          return route.fulfill({ json: [] });
        }
        if (path.startsWith('/assets/factory-')) {
          return serveBundle(route, path.endsWith('.ico') ? '/tb-edge.ico' : '/assets/logo_white.svg', false);
        }
        return serveBundle(route, path, request.isNavigationRequest());
      });

      const page = await context.newPage();
      await page.routeWebSocket(/^ws:\/\/edge\.test\//, () => {});
      await page.goto(`${origin}/login`);
      await expectBrand(page, 'tb-login .login-logo img', expected);
      assert.equal((await page.locator('tb-login h1').innerText()).trim(), expected.name);
      await page.locator('#username-input').fill(user.email);
      await page.locator('#password-input').fill('local-test-password');
      await page.locator('button[type="submit"]').click();
      await expectBrand(page, 'tb-home .tb-logo-title img', expected);
      await page.waitForFunction(brandName => document.querySelector('tb-home-links h1')?.textContent?.includes(brandName), expected.name);
      if (name === 'configured') {
        for (const width of [768, 375]) {
          await page.setViewportSize({ width, height: 900 });
          await page.locator('tb-home .tb-primary-toolbar').getByText(expected.name, { exact: true }).waitFor();
        }
      }
      assert.equal(brandingRequests, 1, 'login and home share one request to the same Edge');
    });
  }
});
