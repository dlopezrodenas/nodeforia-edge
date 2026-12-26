// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cloud.rpc.processor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.common.data.cloud.CloudEvent;
import tech.nodeforia.server.common.data.cloud.CloudEventType;
import tech.nodeforia.server.common.data.edge.EdgeEventActionType;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.section.Section;
import tech.nodeforia.server.common.data.section.SectionSyncPayload;
import tech.nodeforia.server.dao.cloud.CloudSynchronizationManager;
import tech.nodeforia.server.gen.edge.v1.SectionUpdateMsg;
import tech.nodeforia.server.gen.edge.v1.UpdateMsgType;
import tech.nodeforia.server.gen.edge.v1.UplinkMsg;
import tech.nodeforia.server.service.edge.EdgeContextComponent;
import tech.nodeforia.server.service.edge.EdgeMsgConstructorUtils;
import tech.nodeforia.server.dao.section.SectionService;

import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SectionCloudProcessorTest {

    private static final TenantId TENANT_ID = TenantId.fromUUID(UUID.fromString("aaaaaaaa-0000-0000-0000-000000000301"));
    private static final CustomerId CUSTOMER_ID = new CustomerId(UUID.fromString("bbbbbbbb-0000-0000-0000-000000000301"));
    private static final CustomerId OTHER_CUSTOMER_ID = new CustomerId(UUID.fromString("bbbbbbbb-0000-0000-0000-000000000302"));
    private static final SectionId SECTION_ID = new SectionId(UUID.fromString("cccccccc-0000-0000-0000-000000000301"));

    @Mock
    private EdgeContextComponent edgeCtx;
    @Mock
    private SectionService sectionService;
    @Mock
    private CloudSynchronizationManager cloudSynchronizationManager;

    private SectionCloudProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new SectionCloudProcessor();
        ReflectionTestUtils.setField(processor, "edgeCtx", edgeCtx);
        ReflectionTestUtils.setField(processor, "cloudSynchronizationManager", cloudSynchronizationManager);
    }

    private void connectStore() {
        given(cloudSynchronizationManager.getSync()).willReturn(new ThreadLocal<Boolean>());
        given(edgeCtx.getSectionService()).willReturn(sectionService);
    }

    @Test
    void appliesCreatedSectionToLocalStore() {
        connectStore();
        Section section = section(1L);
        given(sectionService.applySectionSync(eq(TENANT_ID), any(Section.class), eq(false))).willReturn(section);
        SectionUpdateMsg msg = EdgeMsgConstructorUtils.constructSectionUpdateMsg(
                UpdateMsgType.ENTITY_CREATED_RPC_MESSAGE, SectionSyncPayload.fromSection(section, false));

        processor.processSectionMsgFromCloud(TENANT_ID, CUSTOMER_ID, msg);

        verify(sectionService).applySectionSync(eq(TENANT_ID), any(Section.class), eq(false));
    }

    @Test
    void appliesTombstoneForDeletedMessage() {
        connectStore();
        Section section = section(4L);
        given(sectionService.applySectionSync(eq(TENANT_ID), any(Section.class), eq(true))).willReturn(section);
        SectionUpdateMsg msg = EdgeMsgConstructorUtils.constructSectionUpdateMsg(
                UpdateMsgType.ENTITY_DELETED_RPC_MESSAGE, SectionSyncPayload.fromSection(section, true));

        processor.processSectionMsgFromCloud(TENANT_ID, CUSTOMER_ID, msg);

        verify(sectionService).applySectionSync(eq(TENANT_ID), any(Section.class), eq(true));
    }

    @Test
    void ignoresInvalidJsonAndForeignCustomers() {
        SectionUpdateMsg invalid = SectionUpdateMsg.newBuilder()
                .setMsgType(UpdateMsgType.ENTITY_CREATED_RPC_MESSAGE)
                .setIdMSB(SECTION_ID.getId().getMostSignificantBits())
                .setIdLSB(SECTION_ID.getId().getLeastSignificantBits())
                .setEntity("{bad json").build();
        processor.processSectionMsgFromCloud(TENANT_ID, CUSTOMER_ID, invalid);

        SectionSyncPayload foreign = SectionSyncPayload.fromSection(section(1L), false);
        foreign.setCustomerId(OTHER_CUSTOMER_ID);
        SectionUpdateMsg foreignMsg = EdgeMsgConstructorUtils.constructSectionUpdateMsg(
                UpdateMsgType.ENTITY_CREATED_RPC_MESSAGE, foreign);
        processor.processSectionMsgFromCloud(TENANT_ID, CUSTOMER_ID, foreignMsg);

        verify(sectionService, never()).applySectionSync(any(), any(), org.mockito.ArgumentMatchers.anyBoolean());
    }

    @Test
    void convertsLocalCloudEventToUplinkWithVersion() {
        Section section = section(3L);
        CloudEvent event = new CloudEvent(TENANT_ID, EdgeEventActionType.UPDATED, SECTION_ID.getId(),
                CloudEventType.SECTION, JacksonUtil.valueToTree(SectionSyncPayload.fromSection(section, false)));

        UplinkMsg uplink = processor.convertCloudEventToUplink(event);

        assertThat(uplink).isNotNull();
        assertThat(uplink.getSectionUpdateMsgCount()).isEqualTo(1);
        SectionUpdateMsg msg = uplink.getSectionUpdateMsg(0);
        assertThat(msg.getMsgType()).isEqualTo(UpdateMsgType.ENTITY_UPDATED_RPC_MESSAGE);
        SectionSyncPayload parsed = JacksonUtil.fromString(msg.getEntity(), SectionSyncPayload.class, true);
        assertThat(parsed.getId()).isEqualTo(SECTION_ID);
        assertThat(parsed.getVersion()).isEqualTo(3L);
        assertThat(parsed.getCustomerId()).isEqualTo(CUSTOMER_ID);
    }

    @Test
    void fullSyncReconcilesOnlySeenSectionsOfEdgeCustomer() {
        connectStore();
        Section first = section(1L);
        Section second = section(2L);
        second.setId(new SectionId(UUID.randomUUID()));
        given(sectionService.applySectionSync(eq(TENANT_ID), any(Section.class), eq(false)))
                .willReturn(first, second);

        processor.startFullSync();
        processor.processSectionMsgFromCloud(TENANT_ID, CUSTOMER_ID,
                EdgeMsgConstructorUtils.constructSectionUpdateMsg(UpdateMsgType.ENTITY_CREATED_RPC_MESSAGE,
                        SectionSyncPayload.fromSection(first, false)));
        processor.processSectionMsgFromCloud(TENANT_ID, CUSTOMER_ID,
                EdgeMsgConstructorUtils.constructSectionUpdateMsg(UpdateMsgType.ENTITY_CREATED_RPC_MESSAGE,
                        SectionSyncPayload.fromSection(second, false)));
        processor.completeFullSync(TENANT_ID, CUSTOMER_ID);

        verify(sectionService).reconcileCustomerSections(TENANT_ID, CUSTOMER_ID,
                Set.of(first.getId().getId(), second.getId().getId()));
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
}
