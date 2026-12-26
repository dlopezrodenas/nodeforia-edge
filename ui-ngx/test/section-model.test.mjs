// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
import assert from 'node:assert/strict';
import { readdir, readFile } from 'node:fs/promises';
import { test } from 'node:test';
import './ts-alias-loader.mjs';

const {
  buildSectionHierarchyIndex,
  collectSectionDescendantIds,
  collectSectionAncestorIds,
  collectSectionSelectionConflicts,
  buildSectionSelectOptions,
  buildSectionPath,
  SECTION_TREE_ROOT
} = await import('../src/app/shared/models/section.model.ts');
const {
  USER_ROLE_CAPABILITIES,
  resolveUserRole,
  hasUserRoleCapability
} = await import('../src/app/shared/models/user-role-permissions.ts');

const section = (id, name, parentId = null) => ({
  id: { entityType: 'SECTION', id },
  name,
  parentSectionId: parentId ? { entityType: 'SECTION', id: parentId } : null
});

const tree = [
  section('root', 'Root'),
  section('child', 'Child', 'root'),
  section('leaf', 'Leaf', 'child'),
  section('other', 'Other')
];

test('builds hierarchy index sorted by name and traverses ancestors/descendants', () => {
  const { sectionMap, childrenMap } = buildSectionHierarchyIndex(tree);
  assert.equal(sectionMap.size, 4);
  assert.deepEqual(childrenMap.get(SECTION_TREE_ROOT).map(s => s.id.id), ['other', 'root']);
  assert.deepEqual([...collectSectionDescendantIds('root', childrenMap)].sort(), ['child', 'leaf']);
  assert.deepEqual([...collectSectionAncestorIds('leaf', sectionMap)].sort(), ['child', 'root']);
  assert.deepEqual(buildSectionPath(sectionMap.get('leaf'), sectionMap).map(s => s.id.id), ['root', 'child', 'leaf']);
});

test('a filtered subtree remains navigable when its parent is outside scope', () => {
  const visible = tree.slice(1, 3);
  const { childrenMap } = buildSectionHierarchyIndex(visible);
  assert.deepEqual(childrenMap.get(SECTION_TREE_ROOT)?.map(s => s.id.id), ['child']);
  assert.deepEqual(buildSectionSelectOptions(visible).map(o => o.value).filter(Boolean), ['child', 'leaf']);
});

test('selection conflicts block ancestor/descendant pairs but allow siblings', () => {
  assert.deepEqual([...collectSectionSelectionConflicts(['root'], tree)].sort(), ['child', 'leaf']);
  assert.deepEqual([...collectSectionSelectionConflicts(['leaf'], tree)].sort(), ['child', 'root']);
  assert.deepEqual([...collectSectionSelectionConflicts(['child'], tree)].sort(), ['leaf', 'root']);
  assert.deepEqual([...collectSectionSelectionConflicts(['root', 'other'], tree)].sort(), ['child', 'leaf']);
  assert.deepEqual([...collectSectionSelectionConflicts(['child', 'other'], tree)].sort(), ['leaf', 'root']);
  assert.equal(collectSectionSelectionConflicts([], tree).size, 0);
});

test('parent selector excludes the edited section and its descendants', () => {
  const options = buildSectionSelectOptions(tree, 'child', 'No parent');
  assert.equal(options[0].value, null);
  assert.equal(options[0].label, 'No parent');
  const values = options.map(o => o.value).filter(Boolean);
  assert.deepEqual(values.sort(), ['other', 'root']);
  assert.ok(!values.includes('child'));
  assert.ok(!values.includes('leaf'));
});

test('minimal role capabilities deny non-admin viewers management actions', () => {
  const admin = { authority: 'CUSTOMER_USER', userRole: 'CUSTOMER_ADMIN' };
  const operator = { authority: 'CUSTOMER_USER', userRole: 'CUSTOMER_OPERATOR' };
  const viewer = { authority: 'CUSTOMER_USER', userRole: 'CUSTOMER_VIEWER' };
  assert.equal(resolveUserRole({ authority: 'CUSTOMER_USER' }), 'CUSTOMER_ADMIN');
  assert.equal(hasUserRoleCapability(admin, 'MANAGE_SECTIONS'), true);
  assert.equal(hasUserRoleCapability(admin, 'MANAGE_CUSTOMER_ENTITIES'), true);
  assert.equal(hasUserRoleCapability(operator, 'MANAGE_SECTIONS'), false);
  assert.equal(hasUserRoleCapability(viewer, 'MANAGE_DASHBOARDS'), false);
  assert.equal(USER_ROLE_CAPABILITIES.TENANT_ADMIN.has('MANAGE_SECTIONS'), true);
});

test('every locale provides section labels and accessibility-relevant texts', async () => {
  const directory = new URL('../src/assets/locale/', import.meta.url);
  const locales = (await readdir(directory)).filter(name => /^locale\.constant-.*\.json$/.test(name));
  assert.ok(locales.length > 0);
  for (const locale of locales) {
    const translations = JSON.parse(await readFile(new URL(locale, directory), 'utf8'));
    assert.ok(translations.section?.sections, locale);
    assert.ok(translations.section?.['add-root'], locale);
    assert.ok(translations.section?.['no-content'], locale);
    assert.ok(translations.entity?.['type-section'], locale);
    assert.ok(translations.action?.['expand-all'], locale);
    assert.ok(translations.action?.['collapse-all'], locale);
  }
});
