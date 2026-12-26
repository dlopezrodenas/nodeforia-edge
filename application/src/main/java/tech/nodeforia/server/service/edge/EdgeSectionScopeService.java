// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.edge;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tech.nodeforia.server.common.data.edge.Edge;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.section.Section;
import tech.nodeforia.server.dao.section.SectionService;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class EdgeSectionScopeService {

    private final SectionService sectionService;

    public boolean isTargetEdgeInScope(TenantId tenantId, Edge sourceEdge, Edge targetEdge) {
        if (sourceEdge == null || sourceEdge.getSectionId() == null) {
            return true;
        }
        if (targetEdge == null || targetEdge.getCustomerId() == null || targetEdge.getSectionId() == null
                || !tenantId.equals(sourceEdge.getTenantId()) || !tenantId.equals(targetEdge.getTenantId())) {
            return false;
        }
        CustomerId sourceCustomerId = sourceEdge.getCustomerId();
        CustomerId targetCustomerId = targetEdge.getCustomerId();
        if (sourceCustomerId == null || targetCustomerId == null || !Objects.equals(sourceCustomerId, targetCustomerId)) {
            return false;
        }
        Set<UUID> subtree = getSectionSubtreeIds(tenantId, sourceCustomerId, sourceEdge.getSectionId());
        return subtree.contains(targetEdge.getSectionId().getId());
    }

    private Set<UUID> getSectionSubtreeIds(TenantId tenantId, CustomerId customerId, SectionId rootSectionId) {
        List<Section> sections = sectionService.findTreeByTenantIdAndCustomerId(tenantId, customerId);
        Map<UUID, Set<UUID>> childrenByParent = new HashMap<>();
        for (Section section : sections) {
            UUID parentId = section.getParentSectionId() != null ? section.getParentSectionId().getId() : null;
            childrenByParent.computeIfAbsent(parentId, ignored -> new HashSet<>()).add(section.getId().getId());
        }
        if (sections.stream().noneMatch(section -> rootSectionId.equals(section.getId()))) {
            return Set.of();
        }
        Set<UUID> result = new HashSet<>();
        Set<UUID> toVisit = new HashSet<>();
        toVisit.add(rootSectionId.getId());
        while (!toVisit.isEmpty()) {
            UUID current = toVisit.iterator().next();
            toVisit.remove(current);
            if (!result.add(current)) {
                continue;
            }
            Set<UUID> children = childrenByParent.get(current);
            if (children != null && !children.isEmpty()) {
                toVisit.addAll(children);
            }
        }
        return result;
    }
}
