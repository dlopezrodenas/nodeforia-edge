// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.section;

import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.PageLink;
import tech.nodeforia.server.common.data.section.Section;
import tech.nodeforia.server.common.data.section.SectionSyncPayload;
import tech.nodeforia.server.dao.eventsourcing.DeleteEntityEvent;
import tech.nodeforia.server.dao.eventsourcing.SaveEntityEvent;
import tech.nodeforia.server.dao.service.DataValidator;
import tech.nodeforia.server.exception.DataValidationException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SectionServiceImpl implements SectionService {

    private final SectionDao sectionDao;
    private final DataValidator<Section> sectionValidator;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public Section saveSection(TenantId tenantId, Section section) {
        log.trace("Executing saveSection [{}]", section);
        Section existing = sectionValidator.validate(section, s -> tenantId);
        validateParent(section, tenantId);
        if (section.getId() == null) {
            section.setId(new SectionId(UUID.randomUUID()));
        }
        if (section.getCreatedTime() <= 0) {
            section.setCreatedTime(System.currentTimeMillis());
        }
        long existingVersion = existing != null && existing.getVersion() != null ? existing.getVersion() : 0L;
        if (existing != null) {
            section.setCreatedTime(existing.getCreatedTime());
        }
        section.setVersion(existingVersion + 1L);
        section.setModifiedTime(System.currentTimeMillis());
        section.setMutationId(UUID.randomUUID());
        section.setPendingUpload(true);
        section.setDeleted(false);
        section.setDeletedTime(null);

        Section saved = sectionDao.save(tenantId, section);
        eventPublisher.publishEvent(SaveEntityEvent.builder()
                .tenantId(saved.getTenantId())
                .entity(saved)
                .oldEntity(existing)
                .created(existing == null)
                .broadcastEvent(true)
                .build());
        return saved;
    }

    private void validateParent(Section section, TenantId tenantId) {
        if (section.getParentSectionId() == null) {
            return;
        }
        if (section.getId() != null && section.getId().equals(section.getParentSectionId())) {
            throw new DataValidationException("Section can't be parent of itself!");
        }
        Section parent = sectionDao.findById(tenantId, section.getParentSectionId().getId());
        if (parent == null) {
            throw new DataValidationException("Parent section does not exist!");
        }
        if (!parent.getCustomerId().equals(section.getCustomerId())) {
            throw new DataValidationException("Parent section must belong to the same customer!");
        }
        if (section.getId() != null && hasAncestor(parent, section.getId(), tenantId)) {
            throw new DataValidationException("Hierarchy cycle is not allowed!");
        }
    }

    private boolean hasAncestor(Section from, SectionId ancestorId, TenantId tenantId) {
        Section current = from;
        Set<SectionId> visited = new HashSet<>();
        while (current.getParentSectionId() != null) {
            if (!visited.add(current.getId()) || ancestorId.equals(current.getParentSectionId())) {
                return true;
            }
            current = sectionDao.findById(tenantId, current.getParentSectionId().getId());
            if (current == null || !from.getCustomerId().equals(current.getCustomerId())) {
                throw new DataValidationException("Invalid section ancestor!");
            }
        }
        return false;
    }

    @Override
    public Section findSectionById(TenantId tenantId, SectionId sectionId) {
        log.trace("Executing findSectionById [{}]", sectionId);
        return sectionDao.findById(tenantId, sectionId.getId());
    }

    @Override
    public Section findSectionByIdIncludingDeleted(TenantId tenantId, SectionId sectionId) {
        return sectionDao.findByIdIncludingDeleted(tenantId, sectionId.getId());
    }

    @Override
    @Transactional
    public void deleteSectionById(TenantId tenantId, SectionId sectionId) {
        log.trace("Executing deleteSectionById [{}]", sectionId);
        Section section = sectionDao.findById(tenantId, sectionId.getId());
        if (section == null) {
            return;
        }
        List<Section> allCustomerSections = sectionDao.findTreeByTenantIdAndCustomerId(tenantId, section.getCustomerId());
        boolean hasChildren = allCustomerSections.stream()
                .anyMatch(s -> sectionId.equals(s.getParentSectionId()));
        if (hasChildren) {
            throw new DataValidationException("Section has child sections and cannot be deleted");
        }
        long version = (section.getVersion() != null ? section.getVersion() : 0L) + 1L;
        Section tombstone = new Section(section);
        tombstone.setVersion(version);
        tombstone.setDeleted(true);
        tombstone.setDeletedTime(System.currentTimeMillis());
        tombstone.setModifiedTime(tombstone.getDeletedTime());
        tombstone.setMutationId(UUID.randomUUID());
        tombstone.setParentSectionId(null);
        Section saved = sectionDao.save(tenantId, tombstone);
        eventPublisher.publishEvent(DeleteEntityEvent.builder()
                .tenantId(tenantId)
                .entity(saved)
                .build());
    }

    @Override
    public PageData<Section> findByTenantIdAndCustomerId(TenantId tenantId, CustomerId customerId, PageLink pageLink) {
        log.trace("Executing findByTenantIdAndCustomerId [{}] [{}]", tenantId, customerId);
        return sectionDao.findByTenantIdAndCustomerId(tenantId, customerId, pageLink);
    }

    @Override
    public List<Section> findTreeByTenantIdAndCustomerId(TenantId tenantId, CustomerId customerId) {
        log.trace("Executing findTreeByTenantIdAndCustomerId [{}] [{}]", tenantId, customerId);
        return sectionDao.findTreeByTenantIdAndCustomerId(tenantId, customerId);
    }

    @Override
    public List<Section> findTreeByTenantIdAndCustomerIdIncludingDeleted(TenantId tenantId, CustomerId customerId) {
        return sectionDao.findTreeByTenantIdAndCustomerIdIncludingDeleted(tenantId, customerId);
    }

    @Override
    @Transactional
    public Section applySectionSync(TenantId tenantId, Section incoming, boolean deleted) {
        if (incoming == null || incoming.getId() == null || incoming.getCustomerId() == null) {
            throw new DataValidationException("Section replication message requires id and customerId!");
        }
        if (!tenantId.equals(incoming.getTenantId()) || incoming.getCustomerId().isNullUid()) {
            throw new DataValidationException("Invalid section replication scope!");
        }
        boolean incomingDeleted = deleted || Boolean.TRUE.equals(incoming.getDeleted());
        incoming.setPendingUpload(false);
        long incomingVersion = incoming.getVersion() != null ? incoming.getVersion() : 1L;

        Section existing = sectionDao.findByIdIncludingDeleted(tenantId, incoming.getId().getId());
        if (existing != null && !existing.getCustomerId().equals(incoming.getCustomerId())) {
            throw new DataValidationException("Section belongs to another customer!");
        }
        if (existing == null) {
            if (incomingDeleted) {
                incoming.setParentSectionId(null);
            } else {
                validateParent(incoming, tenantId);
            }
            incoming.setVersion(incomingVersion);
            incoming.setDeleted(incomingDeleted);
            incoming.setDeletedTime(incomingDeleted ? System.currentTimeMillis() : null);
            if (incoming.getCreatedTime() <= 0) {
                incoming.setCreatedTime(System.currentTimeMillis());
            }
            return sectionDao.save(tenantId, incoming);
        }

        long existingVersion = existing.getVersion() != null ? existing.getVersion() : 1L;
        boolean existingDeleted = Boolean.TRUE.equals(existing.getDeleted());

        if (existingDeleted) {
            // Tombstones are sticky: an edit created offline must not resurrect a deleted section.
            if (!incomingDeleted && incomingVersion > existingVersion) {
                existing.setVersion(incomingVersion);
                existing.setParentSectionId(null);
                existing.setDeletedTime(System.currentTimeMillis());
                return sectionDao.save(tenantId, existing);
            }
            if (incomingDeleted && shouldApplyTombstoneUpdate(existing, incoming, existingVersion, incomingVersion)) {
                return saveSyncedTombstone(tenantId, existing, incoming, incomingVersion);
            }
            return existing;
        }

        if (incomingDeleted) {
            return saveSyncedTombstone(tenantId, existing, incoming, Math.max(incomingVersion, existingVersion));
        }
        if (incomingVersion < existingVersion) {
            return existing;
        }
        if (incomingVersion == existingVersion) {
            int order = compareMutation(incoming, existing);
            if (order == 0 && existing.isPendingUpload() && existing.getMutationId() != null
                    && existing.getMutationId().equals(incoming.getMutationId())) {
                existing.setPendingUpload(false);
                return sectionDao.save(tenantId, existing);
            }
            if (order <= 0) {
                return existing;
            }
        }

        Section merged = new Section(incoming);
        merged.setId(existing.getId());
        merged.setTenantId(tenantId);
        merged.setCustomerId(existing.getCustomerId());
        merged.setCreatedTime(existing.getCreatedTime());
        merged.setVersion(incomingVersion);
        merged.setDeleted(false);
        merged.setDeletedTime(null);
        validateParent(merged, tenantId);
        return sectionDao.save(tenantId, merged);
    }

    private boolean shouldApplyTombstoneUpdate(Section existing, Section incoming, long existingVersion, long incomingVersion) {
        if (incomingVersion != existingVersion) {
            return incomingVersion > existingVersion;
        }
        return compareMutation(incoming, existing) > 0;
    }

    private Section saveSyncedTombstone(TenantId tenantId, Section existing, Section incoming, long version) {
        Section tombstone = new Section(existing);
        tombstone.setVersion(version);
        tombstone.setDeleted(true);
        tombstone.setDeletedTime(System.currentTimeMillis());
        tombstone.setParentSectionId(null);
        if (incoming != null) {
            tombstone.setModifiedTime(incoming.getModifiedTime());
            tombstone.setMutationId(incoming.getMutationId());
            if (incoming.getName() != null) {
                tombstone.setName(incoming.getName());
            }
            tombstone.setAdditionalInfo(incoming.getAdditionalInfo());
        }
        return sectionDao.save(tenantId, tombstone);
    }

    private static int compareMutation(Section left, Section right) {
        long a = left.getModifiedTime() == null ? left.getCreatedTime() : left.getModifiedTime();
        long b = right.getModifiedTime() == null ? right.getCreatedTime() : right.getModifiedTime();
        if (a != b) {
            return Long.compare(a, b);
        }
        if (left.getMutationId() != null && right.getMutationId() != null) {
            return left.getMutationId().compareTo(right.getMutationId());
        }
        return canonical(left, false).compareTo(canonical(right, false));
    }

    private static String canonical(Section section, boolean deleted) {
        try {
            return JacksonUtil.CANONICAL_JSON_MAPPER.writeValueAsString(SectionSyncPayload.fromSection(section, deleted));
        } catch (JsonProcessingException e) {
            return String.valueOf(section);
        }
    }

    @Override
    @Transactional
    public void reconcileCustomerSections(TenantId tenantId, CustomerId customerId, Set<UUID> keepSectionIds) {
        List<Section> sections = sectionDao.findTreeByTenantIdAndCustomerIdIncludingDeleted(tenantId, customerId);
        Set<UUID> keep = keepSectionIds != null ? keepSectionIds : Set.of();
        for (Section section : sections) {
            if (Boolean.TRUE.equals(section.getDeleted())) {
                continue;
            }
            if (section.isPendingUpload() || keep.contains(section.getId().getId())) {
                continue;
            }
            Section tombstone = new Section(section);
            tombstone.setVersion((section.getVersion() != null ? section.getVersion() : 1L) + 1L);
            tombstone.setDeleted(true);
            tombstone.setDeletedTime(System.currentTimeMillis());
            tombstone.setParentSectionId(null);
            sectionDao.save(tenantId, tombstone);
        }
    }
}
