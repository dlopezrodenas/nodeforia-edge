// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
export interface UiBranding {
  platformName: string;
  htmlTitle: string;
  logo: string;
  favicon: string;
  website: string;
}

export const DEFAULT_BRANDING: Readonly<UiBranding> = Object.freeze({
  platformName: 'NodeForIA',
  htmlTitle: 'NodeForIA',
  logo: 'assets/nodeforia-mark.svg',
  favicon: 'assets/nodeforia-mark.svg',
  website: 'https://nodeforia.tech'
});

export function resolveBranding(response: unknown): UiBranding {
  const branding = asRecord(response);
  const assets = asRecord(branding.assets);
  const externalUrls = asRecord(branding.externalUrls);
  return {
    platformName: text(branding.platformName) ?? DEFAULT_BRANDING.platformName,
    htmlTitle: text(branding.htmlTitle) ?? DEFAULT_BRANDING.htmlTitle,
    logo: publicUrl(assets.logoMain, true) ?? DEFAULT_BRANDING.logo,
    favicon: publicUrl(assets.favicon, true) ?? DEFAULT_BRANDING.favicon,
    website: publicUrl(externalUrls.mainWeb) ?? DEFAULT_BRANDING.website
  };
}

function asRecord(value: unknown): Record<string, unknown> {
  return value && typeof value === 'object' && !Array.isArray(value) ? value as Record<string, unknown> : {};
}

function text(value: unknown): string | undefined {
  if (typeof value === 'string') {
    const trimmed = value.trim();
    if (trimmed && !/[<>]/.test(trimmed) && !trimmed.includes('${')) {
      return trimmed;
    }
  }
}

function publicUrl(input: unknown, allowRelative = false): string | undefined {
  const value = text(input);
  if (!value || value.startsWith('//') || /[\\\s]/.test(value) || /^[?#]/.test(value)) {
    return undefined;
  }
  const absolute = /^https?:\/\//i.test(value);
  if (!absolute && (!allowRelative || /^[a-z][a-z\d+.-]*:/i.test(value))) {
    return undefined;
  }
  try {
    const url = new URL(value, allowRelative ? 'https://edge.invalid/' : undefined);
    if (['https:', 'http:'].includes(url.protocol) && !url.username && !url.password) {
      return value;
    }
  } catch {
    return undefined;
  }
}
