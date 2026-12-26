// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.section;

import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.PageLink;
import tech.nodeforia.server.common.data.section.Section;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface SectionService {

    Section saveSection(TenantId tenantId, Section section);

    Section findSectionById(TenantId tenantId, SectionId sectionId);

    Section findSectionByIdIncludingDeleted(TenantId tenantId, SectionId sectionId);

    void deleteSectionById(TenantId tenantId, SectionId sectionId);

    PageData<Section> findByTenantIdAndCustomerId(TenantId tenantId, CustomerId customerId, PageLink pageLink);

    List<Section> findTreeByTenantIdAndCustomerId(TenantId tenantId, CustomerId customerId);

    List<Section> findTreeByTenantIdAndCustomerIdIncludingDeleted(TenantId tenantId, CustomerId customerId);

    /**
     * Applies a section received from a replicated source using the deterministic LWW/tombstone rules.
     * Does not emit local cloud events. Returns the section that remains persisted locally.
     */
    Section applySectionSync(TenantId tenantId, Section section, boolean deleted);

    /**
     * Removes (as tombstones) local active sections of the customer that are not present in a full snapshot.
     */
    void reconcileCustomerSections(TenantId tenantId, CustomerId customerId, Set<UUID> keepSectionIds);
}
