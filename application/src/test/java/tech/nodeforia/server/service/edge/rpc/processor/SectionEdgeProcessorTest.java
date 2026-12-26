// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.edge.rpc.processor.section;

import com.google.common.util.concurrent.Futures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.common.data.edge.Edge;
import tech.nodeforia.server.common.data.edge.EdgeEvent;
import tech.nodeforia.server.common.data.edge.EdgeEventActionType;
import tech.nodeforia.server.common.data.edge.EdgeEventType;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.EdgeId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.section.Section;
import tech.nodeforia.server.common.data.section.SectionSyncPayload;
import tech.nodeforia.server.dao.cloud.CloudSynchronizationManager;
import tech.nodeforia.server.dao.edge.EdgeEventService;
import tech.nodeforia.server.dao.edge.EdgeSynchronizationManager;
import tech.nodeforia.server.dao.edge.EdgeService;
import tech.nodeforia.server.dao.section.SectionService;
import tech.nodeforia.server.gen.edge.v1.DownlinkMsg;
import tech.nodeforia.server.gen.edge.v1.EdgeVersion;
import tech.nodeforia.server.gen.edge.v1.SectionUpdateMsg;
import tech.nodeforia.server.gen.edge.v1.UpdateMsgType;
import tech.nodeforia.server.service.edge.EdgeContextComponent;
import tech.nodeforia.server.service.edge.EdgeMsgConstructorUtils;
import tech.nodeforia.server.service.executors.DbCallbackExecutorService;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SectionEdgeProcessorTest {

    private static final TenantId TENANT_ID = TenantId.fromUUID(UUID.fromString("aaaaaaaa-0000-0000-0000-000000000401"));
    private static final CustomerId CUSTOMER_ID = new CustomerId(UUID.fromString("bbbbbbbb-0000-0000-0000-000000000401"));
    private static final CustomerId OTHER_CUSTOMER_ID = new CustomerId(UUID.fromString("bbbbbbbb-0000-0000-0000-000000000402"));
    private static final SectionId SECTION_ID = new SectionId(UUID.fromString("cccccccc-0000-0000-0000-000000000401"));
    private static final EdgeId SOURCE_EDGE_ID = new EdgeId(UUID.fromString("dddddddd-0000-0000-0000-000000000401"));
    private static final EdgeId OTHER_EDGE_ID = new EdgeId(UUID.fromString("dddddddd-0000-0000-0000-000000000402"));

    @Mock
    private EdgeContextComponent edgeCtx;
    @Mock
    private SectionService sectionService;
    @Mock
    private EdgeService edgeService;
    @Mock
    private EdgeEventService edgeEventService;
    @Mock
    private EdgeSynchronizationManager edgeSynchronizationManager;
    @Mock
    private CloudSynchronizationManager cloudSynchronizationManager;
    @Mock
    private DbCallbackExecutorService dbCallbackExecutorService;

    private SectionEdgeProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new SectionEdgeProcessor();
        ReflectionTestUtils.setField(processor, "edgeCtx", edgeCtx);
        ReflectionTestUtils.setField(processor, "edgeSynchronizationManager", edgeSynchronizationManager);
        ReflectionTestUtils.setField(processor, "cloudSynchronizationManager", cloudSynchronizationManager);
        ReflectionTestUtils.setField(processor, "dbCallbackExecutorService", dbCallbackExecutorService);
    }

    @Test
    void edgeUplinkIsAppliedAndPropagatedToCustomerEdges() throws Exception {
        given(edgeCtx.getSectionService()).willReturn(sectionService);
        given(edgeCtx.getEdgeService()).willReturn(edgeService);
        given(edgeCtx.getEdgeEventService()).willReturn(edgeEventService);
        given(edgeSynchronizationManager.getEdgeId()).willReturn(new ThreadLocal<>());
        org.mockito.Mockito.doAnswer(call -> {
            call.getArgument(0, Runnable.class).run();
            return null;
        }).when(dbCallbackExecutorService).execute(any(Runnable.class));
        given(edgeEventService.saveAsync(any(EdgeEvent.class))).willReturn(Futures.immediateFuture(null));
        Edge source = edge(SOURCE_EDGE_ID, CUSTOMER_ID);
        Edge other = edge(OTHER_EDGE_ID, CUSTOMER_ID);
        Section incoming = section(2L);
        given(sectionService.findSectionByIdIncludingDeleted(TENANT_ID, SECTION_ID)).willReturn(existing(1L));
        given(sectionService.applySectionSync(eq(TENANT_ID), any(Section.class), eq(false))).willReturn(incoming);
        given(edgeService.findEdgesByTenantIdAndCustomerId(eq(TENANT_ID), eq(CUSTOMER_ID), any()))
                .willReturn(new PageData<>(List.of(source, other), 1, 2, false));
        SectionUpdateMsg msg = EdgeMsgConstructorUtils.constructSectionUpdateMsg(
                UpdateMsgType.ENTITY_UPDATED_RPC_MESSAGE, SectionSyncPayload.fromSection(incoming, false));

        processor.processSectionMsgFromEdge(TENANT_ID, source, msg).get();

        ArgumentCaptor<EdgeEvent> captor = ArgumentCaptor.forClass(EdgeEvent.class);
        verify(edgeEventService, times(2)).saveAsync(captor.capture());
        assertThat(captor.getAllValues()).allMatch(event -> event.getType() == EdgeEventType.SECTION
                && event.getAction() == EdgeEventActionType.UPDATED
                && SECTION_ID.getId().equals(event.getEntityId()));
    }

    @Test
    void edgeUplinkRejectsSectionOfAnotherCustomer() {
        Edge source = edge(SOURCE_EDGE_ID, OTHER_CUSTOMER_ID);
        SectionSyncPayload payload = SectionSyncPayload.fromSection(section(1L), false);
        SectionUpdateMsg msg = EdgeMsgConstructorUtils.constructSectionUpdateMsg(
                UpdateMsgType.ENTITY_CREATED_RPC_MESSAGE, payload);

        assertThatThrownBy(() -> processor.processSectionMsgFromEdge(TENANT_ID, source, msg).get())
                .hasRootCauseMessage("Edge can only replicate sections of its own customer");
    }

    @Test
    void convertsSectionEdgeEventToDownlinkWithMessageType() {
        Section tombstone = section(5L);
        tombstone.setDeleted(true);
        EdgeEvent event = new EdgeEvent();
        event.setTenantId(TENANT_ID);
        event.setType(EdgeEventType.SECTION);
        event.setAction(EdgeEventActionType.DELETED);
        event.setEntityId(SECTION_ID.getId());
        event.setBody(JacksonUtil.valueToTree(SectionSyncPayload.fromSection(tombstone, true)));

        DownlinkMsg downlink = processor.convertEdgeEventToDownlink(event, EdgeVersion.V_LATEST);

        assertThat(downlink).isNotNull();
        assertThat(downlink.getSectionUpdateMsgCount()).isEqualTo(1);
        SectionUpdateMsg msg = downlink.getSectionUpdateMsg(0);
        assertThat(msg.getMsgType()).isEqualTo(UpdateMsgType.ENTITY_DELETED_RPC_MESSAGE);
        SectionSyncPayload parsed = JacksonUtil.fromString(msg.getEntity(), SectionSyncPayload.class, true);
        assertThat(parsed.isDeleted()).isTrue();
        assertThat(parsed.getVersion()).isEqualTo(5L);
    }

    private static Edge edge(EdgeId id, CustomerId customerId) {
        Edge edge = new Edge(id);
        edge.setTenantId(TENANT_ID);
        edge.setCustomerId(customerId);
        edge.setName("edge-" + id.getId());
        return edge;
    }

    private static Section section(long version) {
        Section section = new Section(SECTION_ID);
        section.setTenantId(TENANT_ID);
        section.setCustomerId(CUSTOMER_ID);
        section.setName("section");
        section.setVersion(version);
        section.setCreatedTime(1000L);
        return section;
    }

    private static Section existing(long version) {
        Section section = section(version);
        section.setId(SECTION_ID);
        return section;
    }
}
