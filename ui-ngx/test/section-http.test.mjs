// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { test } from 'node:test';
import ts from 'typescript';

// Load the production methods without starting the Angular application.
function load(path, imports = {}) {
  const source = readFileSync(new URL(`../src/app/${path}.ts`, import.meta.url), 'utf8');
  const { outputText } = ts.transpileModule(source, {
    compilerOptions: { module: ts.ModuleKind.CommonJS, target: ts.ScriptTarget.ES2022, experimentalDecorators: true }
  });
  const exports = {};
  const decorator = () => () => {};
  const dependencies = { '@angular/core': { Injectable: decorator, Inject: decorator }, ...imports };
  new Function('require', 'exports', outputText)(name => dependencies[name] ?? {}, exports);
  return exports;
}

const options = load('core/http/http-utils', {
  '@angular/common/http': { HttpHeaders: class {} },
  '../interceptors/interceptor-config': load('core/interceptors/interceptor-config'),
  '../interceptors/interceptor-http-params': {
    InterceptorHttpParams: class {
      constructor(config, params) {
        Object.assign(this, { config, params });
      }
    }
  }
});
const { SectionService } = load('core/http/section.service', { './http-utils': options });
const { DashboardService } = load('core/http/dashboard.service', { './http-utils': options });
const { PageLink } = load('shared/models/page/page-link');
const http = new Proxy({}, { get: (_, method) => (...args) => [method, ...args] });
const sections = new SectionService(http);

test('section page encodes search and preserves sort and tree scope', () => {
  const page = new PageLink(12, 2, ' A & B ', { property: 'name', direction: 'DESC' });
  assert.deepEqual(sections.getCustomerSections('c', page).slice(0, 2),
    ['get', '/api/customer/c/sections?pageSize=12&page=2&textSearch=A%20%26%20B&sortProperty=name&sortOrder=DESC']);
  assert.deepEqual(sections.getCustomerSectionsTree('c').slice(0, 2), ['get', '/api/customer/c/sections/tree']);
});

test('section CRUD preserves payload and save options', () => {
  const section = { name: 'Leaf', customerId: { id: 'c' }, parentSectionId: { id: 's' } };
  const save = sections.saveSection(section, { external: true }, { ignoreErrors: true });
  assert.deepEqual(save.slice(0, 3), ['post', '/api/section', section]);
  assert.equal(save[3].params.config.ignoreErrors, true);
  assert.equal(save[3].params.params.external, true);
  assert.deepEqual(sections.getSection('s').slice(0, 2), ['get', '/api/section/s']);
  assert.deepEqual(sections.deleteSection('s').slice(0, 2), ['delete', '/api/section/s']);
});

test('dashboard assignments replace or clear only the requested customer', () => {
  for (const ids of [['a', 'b'], []]) {
    const request = DashboardService.prototype.updateDashboardCustomerSections.call({ http }, 'd', 'c', ids);
    assert.deepEqual(request.slice(0, 3), ['put', '/api/dashboard/d/customer/c/sections', ids]);
  }
});
