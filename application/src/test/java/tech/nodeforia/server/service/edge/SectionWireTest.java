// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.edge;

import org.junit.jupiter.api.Test;
import tech.nodeforia.server.common.data.edge.Edge;
import tech.nodeforia.server.common.data.edge.EdgeEventActionType;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.EdgeId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.section.Section;
import tech.nodeforia.server.dao.section.SectionService;
import tech.nodeforia.server.gen.edge.v1.DownlinkMsg;
import tech.nodeforia.server.gen.edge.v1.UplinkMsg;
import tech.nodeforia.server.service.edge.rpc.fetch.SectionEdgeEventFetcher;
import tech.nodeforia.server.service.edge.rpc.processor.section.SectionEdgeProcessor;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SectionWireTest {
    private final TenantId tenant = TenantId.fromUUID(UUID.randomUUID());
    private final CustomerId owner = new CustomerId(UUID.randomUUID());
    private final SectionService service = mock(SectionService.class);
    private final SectionEdgeEventFetcher fetcher = new SectionEdgeEventFetcher(service, owner);
    private final Edge edge = new Edge(new EdgeId(UUID.randomUUID()));

    @Test
    void neverSendsSnapshotToReassignedEdge() {
        edge.setTenantId(tenant);
        edge.setCustomerId(new CustomerId(UUID.randomUUID()));
        when(service.findTreeByTenantIdAndCustomerId(tenant, owner)).thenReturn(List.of(section()));
        when(service.findTreeByTenantIdAndCustomerIdIncludingDeleted(tenant, owner)).thenReturn(List.of(section()));
        assertThat(fetcher.fetchEdgeEvents(tenant, edge, null).getData()).isEmpty();
    }

    @Test
    void snapshotTransportsParentsFirstAndExplicitDeletes() throws Exception {
        edge.setTenantId(tenant);
        edge.setCustomerId(owner);
        var root = section();
        var child = section();
        child.setParentSectionId(root.getId());
        var removed = section();
        removed.setDeleted(true);
        when(service.findTreeByTenantIdAndCustomerIdIncludingDeleted(tenant, owner)).thenReturn(List.of(child, root, removed));
        var events = fetcher.fetchEdgeEvents(tenant, edge, null).getData();
        assertThat(events).hasSize(3);
        assertThat(events.get(0).getEntityId()).isEqualTo(root.getId().getId());
        var deletion = events.stream().filter(event -> event.getAction() == EdgeEventActionType.DELETED).findFirst().orElseThrow();
        var down = new SectionEdgeProcessor().convertEdgeEventToDownlink(deletion, null);
        var msg = DownlinkMsg.parseFrom(down.toByteArray()).getSectionUpdateMsg(0);
        assertThat(msg.getEntity()).contains("\"deleted\":true", removed.getId().getId().toString());
        var up = UplinkMsg.newBuilder().addSectionUpdateMsg(msg).build();
        assertThat(UplinkMsg.parseFrom(up.toByteArray()).getSectionUpdateMsg(0)).isEqualTo(msg);
        assertThat(UplinkMsg.SECTIONUPDATEMSG_FIELD_NUMBER).isEqualTo(38);
        assertThat(DownlinkMsg.SECTIONUPDATEMSG_FIELD_NUMBER).isEqualTo(38);
    }

    private Section section() {
        Section section = new Section(new SectionId(UUID.randomUUID()));
        section.setTenantId(tenant);
        section.setCustomerId(owner);
        section.setName("Test");
        section.setVersion(5L);
        return section;
    }
}
