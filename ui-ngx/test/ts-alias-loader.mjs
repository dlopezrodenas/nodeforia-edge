// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
import { registerHooks } from 'node:module';
import { existsSync } from 'node:fs';
import { fileURLToPath } from 'node:url';
import { resolve as resolvePath } from 'node:path';

const root = resolvePath(fileURLToPath(new URL('../src/', import.meta.url)));
const aliases = {
  '@app/': 'app/',
  '@core/': 'app/core/',
  '@shared/': 'app/shared/',
  '@home/': 'app/modules/home/'
};

function resolveFile(base) {
  for (const candidate of [base, `${base}.ts`, `${base}/index.ts`]) {
    if (existsSync(candidate)) {
      return candidate;
    }
  }
  return null;
}

registerHooks({
  resolve(specifier, context, nextResolve) {
    let target = null;
    for (const [alias, relative] of Object.entries(aliases)) {
      if (specifier.startsWith(alias)) {
        target = resolveFile(resolvePath(root, relative + specifier.slice(alias.length)));
        break;
      }
    }
    if (!target && (specifier.startsWith('./') || specifier.startsWith('../')) && context.parentURL?.startsWith('file:')) {
      const parentDir = resolvePath(fileURLToPath(context.parentURL), '..');
      target = resolveFile(resolvePath(parentDir, specifier));
    }
    if (target) {
      return { url: new URL(`file:///${target.replace(/\\/g, '/')}`).href, shortCircuit: true };
    }
    return nextResolve(specifier, context);
  }
});
