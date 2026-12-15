// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
import assert from 'node:assert/strict';
import { readdir, readFile } from 'node:fs/promises';
import { test } from 'node:test';
import { DEFAULT_BRANDING, resolveBranding } from '../src/app/core/http/ui-branding.ts';

test('resolves valid presentation fields without changing the defaults', () => {
  assert.deepEqual(resolveBranding({
    platformName: '  Factory Edge ',
    htmlTitle: 'Factory console',
    assets: { logoMain: '/assets/factory.svg', favicon: 'https://example.test/favicon.ico' },
    externalUrls: { mainWeb: 'https://example.test/' }
  }), {
    platformName: 'Factory Edge',
    htmlTitle: 'Factory console',
    logo: '/assets/factory.svg',
    favicon: 'https://example.test/favicon.ico',
    website: 'https://example.test/'
  });
  assert.equal(DEFAULT_BRANDING.platformName, 'NodeForIA');
});

test('falls back per field when the response is partial, invalid, or absent', () => {
  assert.deepEqual(resolveBranding({
    platformName: 'Plant 2',
    htmlTitle: 42,
    assets: { logoMain: '//untrusted.test/logo.svg', favicon: 'javascript:alert(1)' },
    externalUrls: { mainWeb: 'https://name:password@example.test' }
  }), { ...DEFAULT_BRANDING, platformName: 'Plant 2' });
  assert.deepEqual(resolveBranding({ assets: [] }), DEFAULT_BRANDING);
  assert.deepEqual(resolveBranding(null), DEFAULT_BRANDING);
});

test('every locale provides its own accessible logo label', async () => {
  const directory = new URL('../src/assets/locale/', import.meta.url);
  const locales = (await readdir(directory)).filter(name => /^locale\.constant-.*\.json$/.test(name));
  assert.ok(locales.length > 0);
  for (const locale of locales) {
    const translations = JSON.parse(await readFile(new URL(locale, directory), 'utf8'));
    const label = translations.branding?.['logo-alt'] ?? '';
    assert.match(label, /\{\{name\}\}/, locale);
    assert.doesNotMatch(label, /\?/, locale);
    assert.ok(translations.home?.home, locale);
  }
});
