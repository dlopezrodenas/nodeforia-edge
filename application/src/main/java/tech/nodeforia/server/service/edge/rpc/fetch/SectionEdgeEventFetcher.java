// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.edge.rpc.fetch;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.common.data.edge.Edge;
import tech.nodeforia.server.common.data.edge.EdgeEvent;
import tech.nodeforia.server.common.data.edge.EdgeEventActionType;
import tech.nodeforia.server.common.data.edge.EdgeEventType;
import tech.nodeforia.server.common.data.EdgeUtils;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.PageLink;
import tech.nodeforia.server.common.data.section.Section;
import tech.nodeforia.server.common.data.section.SectionSyncPayload;
import tech.nodeforia.server.dao.section.SectionService;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@AllArgsConstructor
@Slf4j
public class SectionEdgeEventFetcher implements EdgeEventFetcher {

    private final SectionService sectionService;
    private final CustomerId customerId;

    @Override
    public PageLink getPageLink(int pageSize) {
        return null;
    }

    @Override
    public PageData<EdgeEvent> fetchEdgeEvents(TenantId tenantId, Edge edge, PageLink pageLink) {
        if (customerId == null || customerId.isNullUid() || !customerId.equals(edge.getCustomerId())
                || !tenantId.equals(edge.getTenantId())) {
            return new PageData<>();
        }
        List<Section> sections = sectionService.findTreeByTenantIdAndCustomerIdIncludingDeleted(tenantId, customerId);
        List<Section> ordered = orderParentsFirst(sections.stream().filter(s -> !Boolean.TRUE.equals(s.getDeleted())).toList());
        sections.stream().filter(s -> Boolean.TRUE.equals(s.getDeleted())).forEach(ordered::add);
        List<EdgeEvent> result = new ArrayList<>(ordered.size());
        for (Section section : ordered) {
            SectionSyncPayload payload = SectionSyncPayload.fromSection(section, false);
            result.add(EdgeUtils.constructEdgeEvent(tenantId, edge.getId(), EdgeEventType.SECTION,
                    payload.isDeleted() ? EdgeEventActionType.DELETED : EdgeEventActionType.ADDED,
                    section.getId().getId(), JacksonUtil.valueToTree(payload)));
        }
        return new PageData<>(result, 1, result.size(), false);
    }

    private List<Section> orderParentsFirst(List<Section> sections) {
        Map<UUID, Section> byId = new HashMap<>();
        Map<UUID, List<Section>> childrenByParent = new HashMap<>();
        for (Section section : sections) {
            byId.put(section.getId().getId(), section);
        }
        List<Section> roots = new ArrayList<>();
        for (Section section : sections) {
            UUID parentId = section.getParentSectionId() != null ? section.getParentSectionId().getId() : null;
            if (parentId == null || !byId.containsKey(parentId)) {
                roots.add(section);
            } else {
                childrenByParent.computeIfAbsent(parentId, ignored -> new ArrayList<>()).add(section);
            }
        }
        List<Section> ordered = new ArrayList<>(sections.size());
        ArrayDeque<Section> queue = new ArrayDeque<>(roots);
        Set<UUID> visited = new HashSet<>();
        while (!queue.isEmpty()) {
            Section current = queue.poll();
            if (!visited.add(current.getId().getId())) {
                continue;
            }
            ordered.add(current);
            queue.addAll(childrenByParent.getOrDefault(current.getId().getId(), List.of()));
        }
        for (Section section : sections) {
            if (!visited.contains(section.getId().getId())) {
                log.warn("Section [{}] belongs to a hierarchy cycle or disconnected branch; sending anyway", section.getId());
                ordered.add(section);
            }
        }
        return ordered;
    }
}
