// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
import type { BaseData } from '@shared/models/base-data';
import type { CustomerId } from '@shared/models/id/customer-id';
import type { SectionId } from '@shared/models/id/section-id';
import type { TenantId } from '@shared/models/id/tenant-id';

export interface Section extends BaseData<SectionId> {
  tenantId?: TenantId;
  customerId?: CustomerId;
  parentSectionId?: SectionId | null;
  name: string;
  additionalInfo?: {
    description?: string;
    [key: string]: any;
  };
  version?: number;
}

export const SECTION_TREE_ROOT = '__section_root__';

export interface SectionHierarchyIndex {
  sectionMap: Map<string, Section>;
  childrenMap: Map<string, Section[]>;
}

export interface SectionSelectOption {
  value: string | null;
  label: string;
  level: number;
}

export function buildSectionHierarchyIndex(sections: Section[]): SectionHierarchyIndex {
  const sectionMap = new Map<string, Section>();
  const childrenMap = new Map<string, Section[]>();

  for (const section of sections) {
    if (section?.id?.id) {
      sectionMap.set(section.id.id, section);
    }
  }

  for (const section of sectionMap.values()) {
    const parentId = sectionMap.has(section.parentSectionId?.id) ? section.parentSectionId.id : SECTION_TREE_ROOT;
    const children = childrenMap.get(parentId) || [];
    children.push(section);
    childrenMap.set(parentId, children);
  }

  for (const children of childrenMap.values()) {
    children.sort((first, second) => first.name.localeCompare(second.name));
  }

  return { sectionMap, childrenMap };
}

export function collectSectionDescendantIds(sectionId: string, childrenMap: Map<string, Section[]>): Set<string> {
  const descendantIds = new Set<string>();
  const pendingIds = [sectionId];
  while (pendingIds.length) {
    const currentId = pendingIds.pop();
    for (const child of childrenMap.get(currentId) || []) {
      if (!descendantIds.has(child.id.id)) {
        descendantIds.add(child.id.id);
        pendingIds.push(child.id.id);
      }
    }
  }
  return descendantIds;
}

export function collectSectionAncestorIds(sectionId: string, sectionMap: Map<string, Section>): Set<string> {
  const ancestorIds = new Set<string>();
  let current = sectionMap.get(sectionId);
  while (current?.parentSectionId?.id) {
    ancestorIds.add(current.parentSectionId.id);
    current = sectionMap.get(current.parentSectionId.id);
  }
  return ancestorIds;
}

export function collectSectionSelectionConflicts(selectedSectionIds: string[], sections: Section[]): Set<string> {
  const { sectionMap, childrenMap } = buildSectionHierarchyIndex(sections);
  const selectedIds = new Set(selectedSectionIds || []);
  const conflictingIds = new Set<string>();
  for (const selectedId of selectedIds) {
    collectSectionAncestorIds(selectedId, sectionMap).forEach((sectionId) => conflictingIds.add(sectionId));
    collectSectionDescendantIds(selectedId, childrenMap).forEach((sectionId) => conflictingIds.add(sectionId));
  }
  selectedIds.forEach((sectionId) => conflictingIds.delete(sectionId));
  return conflictingIds;
}

export function buildSectionSelectOptions(sections: Section[], excludeSectionId?: string, rootLabel?: string): SectionSelectOption[] {
  const { childrenMap } = buildSectionHierarchyIndex(sections);
  const excludedIds = excludeSectionId ? collectSectionDescendantIds(excludeSectionId, childrenMap) : new Set<string>();
  const options: SectionSelectOption[] = [];

  if (rootLabel) {
    options.push({ value: null, label: rootLabel, level: 0 });
  }

  const walk = (parentId: string, level: number) => {
    for (const section of childrenMap.get(parentId) || []) {
      const sectionId = section.id.id;
      if (sectionId === excludeSectionId || excludedIds.has(sectionId)) {
        continue;
      }
      options.push({
        value: sectionId,
        label: `${'\u00A0\u00A0'.repeat(level)}${section.name}`,
        level
      });
      walk(sectionId, level + 1);
    }
  };

  walk(SECTION_TREE_ROOT, 0);
  return options;
}

export function buildSectionPath(section: Section, sectionMap: Map<string, Section>): Section[] {
  const path: Section[] = [];
  const visited = new Set<string>();
  let current: Section = section;
  while (current?.id?.id && !visited.has(current.id.id)) {
    visited.add(current.id.id);
    path.unshift(current);
    current = current.parentSectionId?.id ? sectionMap.get(current.parentSectionId.id) : null;
  }
  return path;
}
