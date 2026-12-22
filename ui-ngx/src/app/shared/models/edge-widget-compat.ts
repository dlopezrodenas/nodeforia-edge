// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0

/**
 * Widget descriptors created or synchronized by NodeForIA Server use the `nf-` UI
 * component prefix. Edge keeps the `tb-` selectors and styles for its Angular components.
 */
export const toEdgeUiNames = (value?: string): string | undefined =>
  value ? value.replace(/\bnf-/g, 'tb-') : value;

export const normalizeSyncedWidgetDescriptor = <T extends {
  templateHtml?: string;
  templateCss?: string;
  settingsDirective?: string;
  dataKeySettingsDirective?: string;
  latestDataKeySettingsDirective?: string;
  basicModeDirective?: string;
}>(descriptor: T): T => ({
  ...descriptor,
  templateHtml: toEdgeUiNames(descriptor.templateHtml),
  templateCss: toEdgeUiNames(descriptor.templateCss),
  settingsDirective: toEdgeUiNames(descriptor.settingsDirective),
  dataKeySettingsDirective: toEdgeUiNames(descriptor.dataKeySettingsDirective),
  latestDataKeySettingsDirective: toEdgeUiNames(descriptor.latestDataKeySettingsDirective),
  basicModeDirective: toEdgeUiNames(descriptor.basicModeDirective)
});
