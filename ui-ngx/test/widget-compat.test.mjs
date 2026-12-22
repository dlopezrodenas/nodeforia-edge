// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
import assert from 'node:assert/strict';
import { test } from 'node:test';
import { normalizeSyncedWidgetDescriptor, toEdgeUiNames } from '../src/app/shared/models/edge-widget-compat.ts';

test('maps synchronized server widget selectors to Edge components without altering other text', () => {
  assert.equal(toEdgeUiNames('nf-home'), 'tb-home');
  assert.equal(toEdgeUiNames('<nf-value-card-widget [ctx]="ctx"></nf-value-card-widget>'),
    '<tb-value-card-widget [ctx]="ctx"></tb-value-card-widget>');
  assert.equal(toEdgeUiNames('.nf-toast { color: red; }'), '.tb-toast { color: red; }');
  assert.equal(toEdgeUiNames('NodeForIA brand label'), 'NodeForIA brand label');
  assert.equal(toEdgeUiNames('nf_custom'), 'nf_custom');
  assert.equal(toEdgeUiNames(undefined), undefined);
});

test('normalizes synchronized widget descriptors used by Edge rendering and settings', () => {
  const descriptor = normalizeSyncedWidgetDescriptor({
    templateHtml: '<nf-scada-symbol-widget [ctx]="ctx"></nf-scada-symbol-widget>',
    templateCss: '.nf-toast {}',
    settingsDirective: 'nf-scada-symbol-widget-settings',
    dataKeySettingsDirective: 'nf-scada-symbol-key-settings',
    latestDataKeySettingsDirective: 'nf-scada-symbol-latest-settings',
    basicModeDirective: 'nf-scada-symbol-basic-config',
    controllerScript: 'self.onInit = function() {};',
    defaultConfig: '{}'
  });
  assert.equal(descriptor.templateHtml, '<tb-scada-symbol-widget [ctx]="ctx"></tb-scada-symbol-widget>');
  assert.equal(descriptor.templateCss, '.tb-toast {}');
  assert.equal(descriptor.settingsDirective, 'tb-scada-symbol-widget-settings');
  assert.equal(descriptor.dataKeySettingsDirective, 'tb-scada-symbol-key-settings');
  assert.equal(descriptor.latestDataKeySettingsDirective, 'tb-scada-symbol-latest-settings');
  assert.equal(descriptor.basicModeDirective, 'tb-scada-symbol-basic-config');
  assert.equal(descriptor.controllerScript, 'self.onInit = function() {};');
});
