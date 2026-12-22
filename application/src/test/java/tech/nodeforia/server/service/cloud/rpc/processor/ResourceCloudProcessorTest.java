// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cloud.rpc.processor;

import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.common.data.ResourceSubType;
import tech.nodeforia.server.common.data.ResourceType;
import tech.nodeforia.server.common.data.TbResource;
import tech.nodeforia.server.common.data.cloud.CloudEvent;
import tech.nodeforia.server.common.data.cloud.CloudEventType;
import tech.nodeforia.server.common.data.edge.EdgeEventActionType;
import tech.nodeforia.server.common.data.id.TbResourceId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.dao.cloud.CloudSynchronizationManager;
import tech.nodeforia.server.dao.resource.ResourceService;
import tech.nodeforia.server.dao.service.DataValidator;
import tech.nodeforia.server.gen.edge.v1.ResourceUpdateMsg;
import tech.nodeforia.server.gen.edge.v1.UpdateMsgType;
import tech.nodeforia.server.service.edge.EdgeContextComponent;
import tech.nodeforia.server.service.edge.EdgeEntityTenantChecker;
import tech.nodeforia.server.service.edge.EdgeMsgConstructorUtils;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResourceCloudProcessorTest {

    private static final TenantId TENANT_ID = TenantId.fromUUID(UUID.randomUUID());
    private static final TbResourceId RESOURCE_ID = new TbResourceId(UUID.fromString("051c4910-fd8a-11f1-b51d-bb4178287e44"));

    @Mock
    private EdgeContextComponent edgeCtx;
    @Mock
    private ResourceService resourceService;
    @Mock
    private CloudSynchronizationManager cloudSynchronizationManager;
    @Mock
    private EdgeEntityTenantChecker tenantChecker;
    @Mock
    private DataValidator<TbResource> resourceValidator;

    private final ResourceCloudProcessor processor = new ResourceCloudProcessor();

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(processor, "edgeCtx", edgeCtx);
        ReflectionTestUtils.setField(processor, "cloudSynchronizationManager", cloudSynchronizationManager);
        ReflectionTestUtils.setField(processor, "edgeEntityTenantChecker", tenantChecker);
        ReflectionTestUtils.setField(processor, "resourceValidator", resourceValidator);
        when(edgeCtx.getResourceService()).thenReturn(resourceService);
    }

    @ParameterizedTest
    @ValueSource(strings = {"NF_RESOURCE", "TB_RESOURCE"})
    void savesScadaDownlinkWithEitherResourceType(String wireType) {
        when(cloudSynchronizationManager.getSync()).thenReturn(new ThreadLocal<>());
        when(resourceService.findAllTenantResources(eq(TenantId.SYS_TENANT_ID), any())).thenReturn(PageData.emptyPageData());
        when(resourceService.findTenantResourcesByResourceTypeAndPageLink(eq(TENANT_ID), eq(ResourceType.IMAGE), any()))
                .thenReturn(PageData.emptyPageData());
        TbResource source = scadaResource();
        ResourceUpdateMsg message = EdgeMsgConstructorUtils.constructResourceUpdatedMsg(UpdateMsgType.ENTITY_CREATED_RPC_MESSAGE, source);
        ObjectNode payload = JacksonUtil.toJsonNode(message.getEntity()).deepCopy();
        ((ObjectNode) payload.get("id")).put("entityType", wireType);

        processor.processResourceMsgFromCloud(TENANT_ID, message.toBuilder().setEntity(payload.toString()).build());

        ArgumentCaptor<TbResource> stored = ArgumentCaptor.forClass(TbResource.class);
        verify(resourceService).saveResource(stored.capture(), eq(false));
        assertEquals(RESOURCE_ID, stored.getValue().getId());
        assertEquals(TENANT_ID, stored.getValue().getTenantId());
        assertEquals(ResourceSubType.SCADA_SYMBOL, stored.getValue().getResourceSubType());
        assertArrayEquals(source.getData(), stored.getValue().getData());
    }

    @ParameterizedTest
    @EnumSource(value = EdgeEventActionType.class, names = {"ADDED", "UPDATED"})
    void sendsScadaUplinkWithResourceUuidOnlyInProtobuf(EdgeEventActionType action) {
        TbResource source = scadaResource();
        when(resourceService.findResourceById(TENANT_ID, RESOURCE_ID)).thenReturn(source);
        CloudEvent event = new CloudEvent(TENANT_ID, action, RESOURCE_ID.getId(), CloudEventType.TB_RESOURCE, null);

        ResourceUpdateMsg message = processor.convertCloudEventToUplink(event).getResourceUpdateMsg(0);

        assertEquals(RESOURCE_ID.getId(), new UUID(message.getIdMSB(), message.getIdLSB()));
        assertFalse(JacksonUtil.toJsonNode(message.getEntity()).has("id"));
        TbResource payload = JacksonUtil.fromString(message.getEntity(), TbResource.class, true);
        assertArrayEquals(source.getData(), payload.getData());
        assertEquals(ResourceSubType.SCADA_SYMBOL, payload.getResourceSubType());
        assertEquals(RESOURCE_ID, source.getId());
    }

    private static TbResource scadaResource() {
        TbResource resource = new TbResource(RESOURCE_ID);
        resource.setTenantId(TENANT_ID);
        resource.setResourceType(ResourceType.IMAGE);
        resource.setResourceSubType(ResourceSubType.SCADA_SYMBOL);
        resource.setResourceKey("symbol.svg");
        resource.setData("""
                <svg xmlns="http://www.w3.org/2000/svg" xmlns:nf="https://nodeforia.tech/svg">
                  <nf:metadata>{"title":"Symbol"}</nf:metadata>
                  <rect width="20" height="20"/>
                </svg>
                """.getBytes(StandardCharsets.UTF_8));
        return resource;
    }
}
