// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
import assert from 'node:assert/strict';
import { readFile } from 'node:fs/promises';
import { createRequire } from 'node:module';
import { extname, resolve, sep } from 'node:path';
import { test } from 'node:test';

const { chromium } = createRequire(import.meta.url)('playwright');
const bundle = resolve('target/generated-resources/public');
const origin = 'http://edge.test';
const customerId = { entityType: 'CUSTOMER', id: '98b18475-d06e-4ac4-aade-074547a14864' };
const tenantId = { entityType: 'TENANT', id: '386a3739-d06e-4ac4-aade-074547a14864' };
const user = {
  id: { entityType: 'USER', id: 'bee97f66-65f7-49b3-b858-eeff18210771' },
  tenantId, email: 'test@edge.test', authority: 'TENANT_ADMIN', additionalInfo: { lang: 'en_US' }
};
const epoch = Math.floor(Date.now() / 1000);
const part = value => Buffer.from(JSON.stringify(value)).toString('base64url');
const token = `${part({ alg: 'none' })}.${part({
  sub: user.email, userId: user.id.id, tenantId: tenantId.id, scopes: [user.authority], iat: epoch, exp: epoch + 3600
})}.fixture`;
const types = { '.js': 'application/javascript', '.html': 'text/html', '.css': 'text/css',
  '.json': 'application/json', '.svg': 'image/svg+xml', '.ico': 'image/x-icon' };

test('production sections: hierarchy, permissions, relations, Edge, asset and dashboard assignments', async t => {
  const browser = await chromium.launch({ executablePath: process.env.CHROMIUM_PATH });
  t.after(() => browser.close());
  const page = await browser.newPage({ viewport: { width: 1440, height: 900 }, serviceWorkers: 'block' });
  const errors = [];
  const sections = [];
  const firstPage = Promise.withResolvers();
  const edge = { id: { entityType: 'EDGE', id: crypto.randomUUID() }, tenantId, customerId, name: 'Local', type: 'default' };
  const asset = { id: { entityType: 'ASSET', id: crypto.randomUUID() }, tenantId, customerId, name: 'Forklift', type: 'default' };
  const dashboard = { id: { entityType: 'DASHBOARD', id: crypto.randomUUID() }, title: 'Overview', tenantId,
    assignedCustomers: [{ customerId, title: 'Plant' }] };
  let assigned;
  const rejection = 'Relation crosses sibling sections';
  let rejectRelation = true;
  page.setDefaultTimeout(10000);
  page.on('pageerror', error => errors.push(error.message));
  const expectedRejections = [];
  page.on('console', message => {
    if (message.type() !== 'error') return;
    if (message.location().url === `${origin}/api/relation` && message.text().includes('400 (Bad Request)')) {
      expectedRejections.push(message.text());
    } else {
      errors.push(message.text());
    }
  });
  await page.routeWebSocket(/^ws:\/\/edge\.test\//, () => {});
  await page.route('**/*', async route => {
    const request = route.request();
    const url = new URL(request.url());
    if (url.origin !== origin) return route.fulfill({ status: 200, contentType: 'text/css', body: '' });
    const path = url.pathname;
    const json = body => route.fulfill({ json: body });
    if (path === '/api/auth/login') return json({ token, refreshToken: token });
    if (path === `/api/user/${user.id.id}`) return json(user);
    if (path === `/api/edge/info/${edge.id.id}` || path === `/api/edge/${edge.id.id}`) return json(edge);
    if (path === '/api/edge' && request.method() === 'POST') return json(Object.assign(edge, request.postDataJSON()));
    if (path === `/api/asset/${asset.id.id}` || path === `/api/asset/info/${asset.id.id}`) return json(asset);
    if (path === '/api/relations/info') {
      return json([{ from: edge.id, fromName: edge.name, to: asset.id, toName: asset.name, typeGroup: 'COMMON', type: 'Contains' }]);
    }
    if (path === '/api/relation' && request.method() === 'POST') {
      if (rejectRelation) return route.fulfill({ status: 400, json: { message: rejection, errorCode: 31, status: 400 } });
      return json(request.postDataJSON());
    }
    if (path === '/api/dashboard/home') return route.fulfill({ contentType: 'application/json', body: 'null' });
    if (path === '/api/tenant/dashboards') return json({ data: [dashboard], totalPages: 1, totalElements: 1, hasNext: false });
    if (path === `/api/dashboard/${dashboard.id.id}/customers`) return json(dashboard);
    if (path === `/api/dashboard/${dashboard.id.id}/customer/${customerId.id}/sections` && request.method() === 'PUT') {
      assigned = request.postDataJSON();
      return json(dashboard);
    }
    if (path === `/api/customer/${customerId.id}`) return json({ id: customerId, tenantId, title: 'Plant' });
    if (path === `/api/customer/${customerId.id}/sections/tree`) return json(sections);
    if (path === `/api/customer/${customerId.id}/sections`) {
      await firstPage.promise;
      return json({ data: sections, totalPages: 1, totalElements: sections.length, hasNext: false });
    }
    if (path === '/api/section' && request.method() === 'POST') {
      const saved = { ...request.postDataJSON(), id: { entityType: 'SECTION', id: crypto.randomUUID() }, tenantId, createdTime: Date.now() };
      sections.push(saved);
      return json(saved);
    }
    if (path.startsWith('/api/section/')) return json(sections.find(s => path.endsWith(s.id.id)));
    if (path === '/api/system/params' || path === '/api/edge/settings') return json({});
    if (path.startsWith('/api/')) return json([]);
    const file = resolve(bundle, `.${request.isNavigationRequest() ? '/index.html' : path}`);
    assert.ok(file.startsWith(bundle + sep));
    return route.fulfill({ contentType: types[extname(file)] ?? 'application/octet-stream', body: await readFile(file) });
  });
  try {
    await page.goto(`${origin}/login`);
    await page.locator('#username-input').fill(user.email);
    await page.locator('#password-input').fill('local-test-password');
    await page.locator('button[type="submit"]').click();
    await page.locator('tb-home .tb-logo-title img').waitFor();
    await page.goto(`${origin}/customers/${customerId.id}/sections`);
    const tree = page.locator('.nf-customer-sections-tree');
    const action = name => tree.getByRole('button', { name, exact: true });
    await action('Add root section').waitFor();
    await page.locator('.nf-customer-sections-table .no-data-found').filter({ hasText: /Loading/i }).waitFor();
    firstPage.resolve();
    await page.getByText('No sections found', { exact: true }).waitFor();
    assert.ok(await action('Add subsection').isDisabled());
    const create = async (label, name) => {
      await action(label).click();
      const dialog = page.locator('mat-dialog-container');
      await dialog.locator('input[formcontrolname="name"]').fill(name);
      await dialog.getByRole('button', { name: 'Add', exact: true }).click();
      await tree.getByText(name, { exact: true }).waitFor();
    };
    await create('Add root section', 'Warehouse');
    await tree.getByText('Warehouse', { exact: true }).click();
    await page.keyboard.press('Escape');
    await create('Add subsection', 'Storage');
    assert.equal(sections[0].customerId.id, customerId.id);
    assert.equal(sections[1].parentSectionId.id, sections[0].id.id);
    assert.ok(await action('Delete selected section').isDisabled());
    await page.goto(`${origin}/customers/${customerId.id}/sections`);
    await tree.getByText('Warehouse', { exact: true }).click();
    const panel = page.locator('tb-details-panel');
    await panel.locator('button.tb-btn-header').filter({ hasText: 'edit' }).click();
    await panel.locator('mat-select[formcontrolname="parentSectionId"]').click();
    await page.getByRole('option', { name: 'Root section' }).waitFor();
    assert.equal(await page.getByRole('option', { name: /Warehouse|Storage/ }).count(), 0);
    await page.keyboard.press('Escape');
    await page.goto(`${origin}/edgeManagement/instances/${edge.id.id}`);
    const scope = page.locator('mat-select[formcontrolname="sectionId"]');
    await scope.waitFor();
    await page.locator('button.tb-btn-header').filter({ hasText: 'edit' }).click();
    await scope.click();
    await page.getByRole('option', { name: 'Storage' }).click();
    await Promise.all([
      page.waitForResponse(response => response.url() === `${origin}/api/edge` && response.request().method() === 'POST'),
      page.locator('button.tb-btn-header').filter({ hasText: 'done' }).click()
    ]);
    assert.equal(edge.sectionId.id, sections[1].id.id);
    await page.getByRole('tab', { name: 'Relations', exact: true }).click();
    await page.locator('mat-row button').filter({ hasText: 'edit' }).click();
    const dialog = page.locator('mat-dialog-container');
    await dialog.locator('#tb-json-input .ace_content').click();
    await page.keyboard.press('Control+a');
    await page.keyboard.insertText('{"checked":true}');
    await dialog.locator('#tb-json-input .ace_line').filter({ hasText: 'checked' }).waitFor();
    const save = dialog.locator('button[type="submit"]');
    await save.click();
    await dialog.getByRole('alert').filter({ hasText: rejection }).waitFor();
    rejectRelation = false;
    await save.click();
    await dialog.waitFor({ state: 'hidden' });
    assert.equal(expectedRejections.length, 1);
    sections.push({ ...sections[0], id: { entityType: 'SECTION', id: crypto.randomUUID() }, name: 'Lab' });
    await page.goto(`${origin}/assets/${asset.id.id}`);
    await page.locator('button.tb-btn-header').filter({ hasText: 'edit' }).click();
    await page.locator('mat-select[formcontrolname="sectionIds"]').click();
    await page.getByRole('option', { name: 'Storage' }).click();
    assert.ok(await page.getByRole('option', { name: 'Warehouse' }).isDisabled());
    assert.ok(await page.getByRole('option', { name: 'Lab' }).isEnabled());
    await page.keyboard.press('Escape');
    dashboard.sectionAssignments = [{ customerId, sectionIds: [sections[1].id] }];
    await page.goto(`${origin}/dashboards`);
    await page.locator('mat-row button').filter({ hasText: 'assignment_ind' }).click();
    await dialog.locator('mat-select[multiple]').click();
    const storage = page.getByRole('option', { name: 'Storage' });
    assert.equal(await storage.getAttribute('aria-selected'), 'true');
    assert.ok(await page.getByRole('option', { name: 'Warehouse' }).isDisabled());
    await page.getByRole('option', { name: 'Lab' }).click();
    await page.keyboard.press('Escape');
    await dialog.locator('button[type="submit"]').click();
    await dialog.waitFor({ state: 'hidden' });
    assert.deepEqual(assigned.sort(), [sections[1].id.id, sections[2].id.id].sort());
    Object.assign(user, { authority: 'CUSTOMER_USER', customerId, userRole: 'CUSTOMER_VIEWER' });
    for (const [ids, names] of [[[0], ['Warehouse', 'Storage']], [[1], ['Storage']], [[1, 2], ['Storage', 'Lab']]]) {
      const viewer = `${part({ alg: 'none' })}.${part({
        sub: user.email, userId: user.id.id, tenantId: tenantId.id, scopes: [user.authority],
        customerId: customerId.id, userRole: user.userRole, sectionIds: ids.map(i => sections[i].id.id),
        iat: epoch, exp: epoch + 3600
      })}.fixture`;
      await page.evaluate(jwt => localStorage.setItem('jwt_token', jwt), viewer);
      await page.goto(`${origin}/hierarchy`);
      const links = page.locator('.nf-section-link');
      await links.first().waitFor();
      assert.deepEqual((await links.allInnerTexts()).map(s => s.trim()).sort(), names.sort());
    }
    await page.goto(`${origin}/customers/${customerId.id}/sections`);
    await tree.waitFor();
    assert.equal(await action('Add root section').count(), 0);
    assert.deepEqual(errors, []);
  } catch (error) {
    firstPage.resolve();
    t.diagnostic(JSON.stringify({ url: page.url(), errors: errors.map(e => e.split('\n')[0]).slice(0, 8),
      text: (await page.locator('body').innerText()).slice(-500) }));
    throw error;
  }
});
