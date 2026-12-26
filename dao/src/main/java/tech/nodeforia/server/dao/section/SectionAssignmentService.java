// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.section;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.section.Section;
import tech.nodeforia.server.dao.exception.IncorrectParameterException;
import tech.nodeforia.server.exception.DataValidationException;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SectionAssignmentService {

    private final SectionService sectionService;

    public boolean hasDirectSections(Collection<SectionId> sectionIds) {
        return sectionIds != null && !sectionIds.isEmpty();
    }

    public Set<UUID> resolveSectionScopeIds(TenantId tenantId, CustomerId customerId, Collection<SectionId> sectionIds) {
        if (!hasDirectSections(sectionIds) || customerId == null || customerId.isNullUid()) {
            return Set.of();
        }
        return resolveSectionScopeIds(sectionService.findTreeByTenantIdAndCustomerId(tenantId, customerId), sectionIds);
    }

    public Set<UUID> resolveSectionScopeIds(List<Section> sections, Collection<SectionId> sectionIds) {
        SectionTree tree = indexTree(sections);
        Set<UUID> scopeIds = new LinkedHashSet<>();
        for (SectionId sectionId : sectionIds) {
            if (sectionId == null) {
                throw new IncorrectParameterException("Section id is required!");
            }
            if (!tree.sectionsById.containsKey(sectionId.getId())) {
                throw new IncorrectParameterException("Section with id [" + sectionId + "] is not found!");
            }
            collectSubtreeIds(tree.childrenByParentId, sectionId.getId(), scopeIds);
        }
        return scopeIds;
    }

    public boolean hasScopedAccess(TenantId tenantId, CustomerId customerId, Collection<SectionId> directUserSections, Collection<SectionId> entitySections) {
        if (!hasDirectSections(directUserSections)) {
            return true;
        }
        if (!hasDirectSections(entitySections)) {
            return false;
        }
        Set<UUID> scopedSectionIds = resolveSectionScopeIds(tenantId, customerId, directUserSections);
        for (SectionId entitySection : entitySections) {
            if (entitySection != null && scopedSectionIds.contains(entitySection.getId())) {
                return true;
            }
        }
        return false;
    }

    public boolean hasScopedAssignment(TenantId tenantId, CustomerId customerId, Collection<SectionId> directUserSections,
                                       Collection<SectionId> requestedSectionIds) {
        if (!hasDirectSections(directUserSections)) {
            return true;
        }
        if (!hasDirectSections(requestedSectionIds)) {
            return false;
        }
        Set<UUID> scopedSectionIds = resolveSectionScopeIds(tenantId, customerId, directUserSections);
        return requestedSectionIds.stream()
                .allMatch(sectionId -> sectionId != null && scopedSectionIds.contains(sectionId.getId()));
    }

    public void validateCustomerSections(TenantId tenantId, CustomerId customerId, Collection<SectionId> sectionIds, String entityName) {
        if (!hasDirectSections(sectionIds)) {
            return;
        }
        if (customerId == null || customerId.isNullUid()) {
            throw new DataValidationException(entityName + " sections require a customer assignment!");
        }
        SectionTree tree = loadTree(tenantId, customerId);
        Set<UUID> validatedIds = new LinkedHashSet<>();
        for (SectionId sectionId : sectionIds) {
            if (sectionId == null) {
                throw new DataValidationException(entityName + " requires valid section ids!");
            }
            Section section = tree.sectionsById.get(sectionId.getId());
            if (section == null) {
                section = sectionService.findSectionById(tenantId, sectionId);
            }
            if (section == null || !Objects.equals(tenantId, section.getTenantId())) {
                throw new DataValidationException(entityName + " references a non-existent section!");
            }
            if (!Objects.equals(customerId, section.getCustomerId())) {
                throw new DataValidationException(entityName + " can't be assigned to sections from a different customer!");
            }
            validatedIds.add(sectionId.getId());
        }
        validateNoAncestorOverlap(tree.sectionsById, validatedIds, entityName);
    }

    public void validateRelationSections(TenantId tenantId, CustomerId customerId, Collection<SectionId> fromSections,
                                         Collection<SectionId> toSections) {
        if (!hasDirectSections(fromSections) || !hasDirectSections(toSections)) {
            return;
        }
        SectionTree tree = loadTree(tenantId, customerId);
        Set<UUID> targetIds = new HashSet<>();
        for (SectionId toSection : toSections) {
            if (toSection != null) {
                targetIds.add(toSection.getId());
            }
        }
        if (targetIds.isEmpty()) {
            return;
        }
        for (SectionId fromSection : fromSections) {
            if (fromSection == null) {
                continue;
            }
            Set<UUID> subtree = new HashSet<>();
            collectSubtreeIds(tree.childrenByParentId, fromSection.getId(), subtree);
            if (subtree.stream().anyMatch(targetIds::contains)) {
                return;
            }
        }
        throw new DataValidationException("Relation between these sections is not allowed: target must be in the same or a descendant section!");
    }

    private void validateNoAncestorOverlap(Map<UUID, Section> sectionsById, Set<UUID> sectionIds, String entityName) {
        for (UUID sectionId : sectionIds) {
            Section current = sectionsById.get(sectionId);
            Set<UUID> visited = new HashSet<>();
            while (current != null && current.getParentSectionId() != null) {
                UUID parentId = current.getParentSectionId().getId();
                if (!visited.add(parentId)) {
                    throw new DataValidationException("Hierarchy cycle is not allowed!");
                }
                if (sectionIds.contains(parentId)) {
                    throw new DataValidationException(entityName + " can't be assigned to both a parent section and its child section!");
                }
                current = sectionsById.get(parentId);
            }
        }
    }

    private SectionTree loadTree(TenantId tenantId, CustomerId customerId) {
        return indexTree(sectionService.findTreeByTenantIdAndCustomerId(tenantId, customerId));
    }

    private SectionTree indexTree(List<Section> sections) {
        Map<UUID, Section> sectionsById = new HashMap<>();
        Map<UUID, Set<UUID>> childrenByParentId = new HashMap<>();
        for (Section section : sections) {
            sectionsById.put(section.getId().getId(), section);
            UUID parentId = section.getParentSectionId() != null ? section.getParentSectionId().getId() : null;
            childrenByParentId.computeIfAbsent(parentId, ignored -> new HashSet<>()).add(section.getId().getId());
        }
        return new SectionTree(sectionsById, childrenByParentId);
    }

    private void collectSubtreeIds(Map<UUID, Set<UUID>> childrenByParentId, UUID rootId, Set<UUID> result) {
        if (!result.add(rootId)) {
            return;
        }
        for (UUID childId : childrenByParentId.getOrDefault(rootId, Set.of())) {
            collectSubtreeIds(childrenByParentId, childId, result);
        }
    }

    private record SectionTree(Map<UUID, Section> sectionsById, Map<UUID, Set<UUID>> childrenByParentId) {
    }
}
