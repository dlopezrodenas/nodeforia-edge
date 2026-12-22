// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
import assert from 'node:assert/strict';
import { execFileSync } from 'node:child_process';
import { readFile } from 'node:fs/promises';
import { createRequire } from 'node:module';
import { extname, resolve, sep } from 'node:path';
import { test } from 'node:test';

const { chromium } = createRequire(import.meta.url)('playwright');
const bundle = resolve(process.env.SCADA_BUNDLE ?? 'target/generated-resources/public');
const origin = 'http://edge.test';
const fixture = 'application/src/main/data/json/system/scada_symbols/battery-hp.svg';
const widgetFixture = '../../application/src/main/data/json/system/widget_types/scada_symbol.json';
const serverNamespace = 'https://nodeforia.tech/svg';
const imagePath = '/api/images/tenant/symbol.svg';
const tenantId = { entityType: 'TENANT', id: '98b18475-d06e-4ac4-aade-074547a14864' };
const userId = { entityType: 'USER', id: 'bee97f66-65f7-49b3-b858-eeff18210771' };
const user = { id: userId, tenantId, email: 'test@edge.test', authority: 'TENANT_ADMIN', additionalInfo: { lang: 'en_US' } };
const epoch = Math.floor(Date.now() / 1000);
const jwtPart = value => Buffer.from(JSON.stringify(value)).toString('base64url');
const token = `${jwtPart({ alg: 'none' })}.${jwtPart({
  sub: user.email, userId: userId.id, tenantId: tenantId.id, scopes: [user.authority], iat: epoch, exp: epoch + 3600
})}.fixture`;
const contentTypes = {
  '.html': 'text/html', '.js': 'application/javascript', '.css': 'text/css',
  '.json': 'application/json', '.svg': 'image/svg+xml'
};

async function openSymbol(t, browser, svg, title, widgetTypeOverride) {
  const context = await browser.newContext({ viewport: { width: 1440, height: 900 }, serviceWorkers: 'block' });
  t.after(() => context.close());
  const image = {
    tenantId, title, resourceKey: 'symbol.svg', fileName: 'symbol.svg', resourceSubType: 'SCADA_SYMBOL',
    link: imagePath, descriptor: { mediaType: 'image/svg+xml' }
  };
  const saves = [];
  const widgetType = widgetTypeOverride ?? JSON.parse(await readFile(new URL(widgetFixture, import.meta.url), 'utf8'));
  await context.route('**/*', async route => {
    const request = route.request();
    const url = new URL(request.url());
    if (url.origin !== origin) {
      return route.abort();
    }
    const path = url.pathname;
    if (path === '/api/auth/login') {
      return route.fulfill({ json: { token, refreshToken: token } });
    }
    if (path === '/api/widgetType' && url.searchParams.get('fqn') === 'system.scada_symbol') {
      return route.fulfill({ json: { ...widgetType, fqn: 'system.scada_symbol' } });
    }
    if (path === `/api/user/${userId.id}`) {
      return route.fulfill({ json: user });
    }
    if (path === `${imagePath}/info`) {
      if (request.method() === 'PUT') {
        image.title = request.postDataJSON().title;
      }
      return route.fulfill({ json: image });
    }
    if (path === imagePath) {
      if (request.method() === 'PUT') {
        const formData = await new Response(request.postDataBuffer(), {
          headers: { 'Content-Type': request.headers()['content-type'] }
        }).formData();
        svg = await formData.get('file').text();
        saves.push(svg);
        return route.fulfill({ json: image });
      }
      return route.fulfill({ contentType: 'image/svg+xml', body: svg });
    }
    if (path === '/api/system/params' || path === '/api/edge/settings') {
      return route.fulfill({ json: {} });
    }
    if (path === '/api/dashboard/home' || path === '/api/noauth/uiSettings/branding') {
      return route.fulfill({ contentType: 'application/json', body: 'null' });
    }
    if (path.startsWith('/api/')) {
      return route.fulfill({ json: [] });
    }
    const file = resolve(bundle, `.${request.isNavigationRequest() ? '/index.html' : path}`);
    assert.ok(file.startsWith(bundle + sep));
    try {
      return await route.fulfill({ contentType: contentTypes[extname(file)] ?? 'application/octet-stream', body: await readFile(file) });
    } catch (error) {
      if (error.code !== 'ENOENT') {
        throw error;
      }
      return route.fulfill({ status: 404 });
    }
  });
  const page = await context.newPage();
  page.setDefaultTimeout(10_000);
  await page.routeWebSocket(/^ws:\/\/edge\.test\//, () => {});
  await page.goto(`${origin}/login`);
  await page.locator('#username-input').fill(user.email);
  await page.locator('#password-input').fill('local-test-password');
  await page.locator('button[type="submit"]').click();
  await page.locator('tb-home').waitFor();
  await page.goto(`${origin}/resources/scada-symbols/tenant/symbol.svg`);
  const titleField = page.locator('tb-scada-symbol-metadata input[formcontrolname="title"]');
  await titleField.waitFor();
  return { page, titleField, saves };
}

async function inspectSvg(page, svg) {
  return page.evaluate(content => {
    const doc = new DOMParser().parseFromString(content, 'image/svg+xml');
    const root = doc.documentElement;
    if (doc.querySelector('parsererror')) {
      throw new Error('Saved symbol is not valid SVG');
    }
    const metadata = [...doc.getElementsByTagNameNS('*', 'metadata')].filter(el => ['nf', 'tb'].includes(el.prefix));
    return {
      bindings: Object.fromEntries([...root.attributes].filter(attr => attr.prefix === 'xmlns').map(attr => [attr.localName, attr.value])),
      metadata: metadata.map(el => ({
        prefix: el.prefix, uri: el.namespaceURI, revision: el.getAttribute('data-revision'), data: JSON.parse(el.textContent)
      })),
      tags: [...root.querySelectorAll('*')].flatMap(el => [...el.attributes]
        .filter(attr => attr.localName === 'tag' && ['nf', 'tb'].includes(attr.prefix))
        .map(attr => [attr.prefix, attr.namespaceURI, attr.value])),
      geometry: [...root.querySelectorAll('path, rect, circle, ellipse, polygon, polyline, line')].map(el =>
        [el.localName, ...[...el.attributes].filter(attr => /^(d|points|transform|fill|stroke|[cr]?[xy][12]?|r|width|height)$/.test(attr.name))
          .map(attr => [attr.name, attr.value])]),
      viewBox: root.getAttribute('viewBox')
    };
  }, svg);
}

test('Edge SCADA editor preserves existing symbols and initializes new ones', async t => {
  const browser = await chromium.launch({ executablePath: process.env.CHROMIUM_PATH });
  t.after(() => browser.close());
  assert.ok(process.env.SCADA_SERVER_REPO, 'Set SCADA_SERVER_REPO to the reference server checkout');
  const serverFixture = revision => execFileSync('git', ['show', `${revision}:${fixture}`], {
    cwd: process.env.SCADA_SERVER_REPO, encoding: 'utf8'
  });
  const edgeSvg = await readFile(new URL(`../../${fixture}`, import.meta.url), 'utf8');
  const freshSvg = '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><rect width="100" height="100" fill="green"/></svg>';

  for (const [name, original, existing] of [
    ['Edge', edgeSvg, true],
    ['server', serverFixture('0d2340f54').replace('<nf:metadata ', '<nf:metadata data-revision="fixture" '), true],
    ['historical server', serverFixture('ab87fe7e8'), true],
    ['new', freshSvg, false]
  ]) {
    await t.test(name, async t => {
      const { page, titleField, saves } = await openSymbol(t, browser, original, name);
      const before = await inspectSvg(page, original);
      const editor = page.locator('tb-scada-symbol-editor');
      await editor.locator('svg rect, svg path').first().waitFor({ state: 'attached' });
      assert.equal(await titleField.inputValue(), before.metadata[0]?.data.title ?? '', 'opening must load existing metadata');
      let expected = before;
      for (const title of [`${name} first edit`, `${name} second edit`]) {
        await titleField.fill(title);
        const apply = page.getByRole('button', { name: /apply/i }).filter({ visible: true });
        const reload = page.waitForResponse(response => response.url() === origin + imagePath && response.request().method() === 'GET');
        await apply.click();
        await reload;
        await apply.waitFor();
        const saved = await inspectSvg(page, saves.at(-1));
        if (existing || saves.length > 1) {
          assert.deepEqual(saved.bindings, expected.bindings);
          assert.deepEqual(saved.metadata, expected.metadata.map(entry => ({ ...entry, data: { ...entry.data, title } })));
        } else {
          assert.deepEqual(saved.bindings, { nf: serverNamespace });
          assert.equal(saved.metadata.length, 1);
          assert.equal(saved.metadata[0].prefix, 'nf');
          assert.equal(saved.metadata[0].uri, serverNamespace);
          assert.equal(saved.metadata[0].data.title, title);
        }
        assert.deepEqual(saved.tags, before.tags);
        assert.deepEqual(saved.geometry, before.geometry);
        assert.equal(saved.viewBox, before.viewBox);
        expected = saved;
      }
      assert.equal(saves.length, 2);
      await page.getByRole('button', { name: /preview/i }).filter({ visible: true }).click();
      const rendered = page.locator('tb-scada-symbol-widget svg').filter({ has: page.locator('rect, path') }).first();
      await rendered.waitFor();
      assert.equal(await rendered.locator('nf\\:metadata, tb\\:metadata').count(), 0, 'metadata is not rendered as geometry');
      if (existing) {
        const { prefix } = before.metadata[0];
        await rendered.locator(`[${prefix}\\:tag="background"][fill="#666666"]`).waitFor();
      }
    });
  }

  await t.test('synchronized server widget descriptor renders preview', async t => {
    const serverWidget = JSON.parse(await readFile(new URL(widgetFixture, import.meta.url), 'utf8'));
    const descriptor = serverWidget.descriptor;
    const toServer = value => value?.replace(/\btb-/g, 'nf-');
    serverWidget.descriptor = {
      ...descriptor,
      templateHtml: toServer(descriptor.templateHtml),
      templateCss: toServer(descriptor.templateCss),
      settingsDirective: toServer(descriptor.settingsDirective),
      dataKeySettingsDirective: toServer(descriptor.dataKeySettingsDirective),
      latestDataKeySettingsDirective: toServer(descriptor.latestDataKeySettingsDirective),
      basicModeDirective: toServer(descriptor.basicModeDirective)
    };
    assert.match(serverWidget.descriptor.templateHtml, /<nf-scada-symbol-widget/);
    const { page } = await openSymbol(t, browser, edgeSvg, 'Synchronized server widget', serverWidget);
    await page.getByRole('button', { name: /preview/i }).filter({ visible: true }).click();
    const rendered = page.locator('tb-scada-symbol-widget svg').filter({ has: page.locator('rect, path') }).first();
    await rendered.waitFor();
    assert.equal(await rendered.locator('nf\\:metadata, tb\\:metadata').count(), 0);
    await rendered.locator('[tb\\:tag="background"][fill="#666666"]').waitFor();
  });

  await t.test('invalid XML is not saved', async t => {
    const { page, titleField, saves } = await openSymbol(t, browser, freshSvg, 'Invalid XML');
    await titleField.fill('Invalid XML');
    await page.getByText('XML', { exact: true }).click();
    const input = page.locator('tb-svg-xml textarea.ace_text-input');
    await input.waitFor();
    await input.press('ControlOrMeta+a');
    await page.keyboard.insertText('<svg><rect></svg>');
    const apply = page.getByRole('button', { name: /apply/i }).filter({ visible: true });
    // Ace may flag malformed XML before saving; the XML parser also rejects it at save time.
    if (await apply.isEnabled()) {
      await apply.click();
      await page.getByText(/opening and ending tag mismatch/i).first().waitFor();
    } else {
      assert.ok(await apply.isDisabled());
    }
    assert.deepEqual(saves, []);
  });
});
