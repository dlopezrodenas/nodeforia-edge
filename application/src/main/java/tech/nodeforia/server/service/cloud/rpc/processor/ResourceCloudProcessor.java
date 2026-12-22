// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cloud.rpc.processor;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Component;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.common.data.EdgeUtils;
import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.ResourceType;
import tech.nodeforia.server.common.data.StringUtils;
import tech.nodeforia.server.common.data.TbResource;
import tech.nodeforia.server.common.data.cloud.CloudEvent;
import tech.nodeforia.server.common.data.cloud.CloudEventType;
import tech.nodeforia.server.common.data.id.TbResourceId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.page.PageDataIterable;
import tech.nodeforia.server.gen.edge.v1.ResourceUpdateMsg;
import tech.nodeforia.server.gen.edge.v1.UplinkMsg;
import tech.nodeforia.server.queue.util.TbCoreComponent;
import tech.nodeforia.server.service.edge.rpc.processor.resource.BaseResourceProcessor;

import java.util.UUID;

@Slf4j
@Component
@TbCoreComponent
public class ResourceCloudProcessor extends BaseResourceProcessor {

    public ListenableFuture<Void> processResourceMsgFromCloud(TenantId tenantId, ResourceUpdateMsg resourceUpdateMsg) {
        TbResourceId tbResourceId = new TbResourceId(new UUID(resourceUpdateMsg.getIdMSB(), resourceUpdateMsg.getIdLSB()));
        try {
            cloudSynchronizationManager.getSync().set(true);
            switch (resourceUpdateMsg.getMsgType()) {
                case ENTITY_CREATED_RPC_MESSAGE:
                case ENTITY_UPDATED_RPC_MESSAGE:
                    TbResource tbResource = readResource(resourceUpdateMsg);
                    if (tbResource == null) {
                        throw new RuntimeException("[{" + tenantId + "}] resourceUpdateMsg {" + resourceUpdateMsg + "} cannot be converted to tb resource");
                    }
                    deleteSystemResourceIfAlreadyExists(tbResourceId, tbResource.getResourceType(), tbResource.getResourceKey());
                    Pair<Boolean, TbResourceId> resultPair = renamePreviousResource(tenantId, tbResourceId, tbResource.getResourceType(), tbResource.getResourceKey());
                    saveOrUpdateTbResource(tenantId, tbResourceId, tbResource);
                    if (resultPair.getFirst()) {
                        edgeCtx.getResourceService().deleteResource(tenantId, resultPair.getSecond(), true);
                    }
                    break;
                case ENTITY_DELETED_RPC_MESSAGE:
                    TbResource tbResourceToDelete = edgeCtx.getResourceService().findResourceById(tenantId, tbResourceId);
                    if (tbResourceToDelete != null) {
                        edgeCtx.getResourceService().deleteResource(tenantId, tbResourceId, true);
                    }
                    break;
                case UNRECOGNIZED:
                    return handleUnsupportedMsgType(resourceUpdateMsg.getMsgType());
            }
        } finally {
            cloudSynchronizationManager.getSync().remove();
        }
        return Futures.immediateFuture(null);
    }

    private TbResource readResource(ResourceUpdateMsg message) {
        String entity = message.getEntity();
        JsonNode payload = JacksonUtil.toJsonNode(entity);
        if (payload != null && payload.path("id") instanceof ObjectNode id && "NF_RESOURCE".equals(id.path("entityType").asText())) {
            id.put("entityType", EntityType.TB_RESOURCE.name());
            entity = payload.toString();
        }
        return JacksonUtil.fromString(entity, TbResource.class, true);
    }

    private Pair<Boolean, TbResourceId> renamePreviousResource(TenantId tenantId, TbResourceId tbResourceId, ResourceType resourceType, String resourceKey) {
        PageDataIterable<TbResource> resourcesIterable = new PageDataIterable<>(link -> edgeCtx.getResourceService().findTenantResourcesByResourceTypeAndPageLink(tenantId, resourceType, link), 1024);
        for (TbResource tbResource : resourcesIterable) {
            if (tbResource.getResourceKey().equals(resourceKey) && !tbResourceId.equals(tbResource.getId())) {
                tbResource.setResourceKey(StringUtils.randomAlphanumeric(15) + resourceKey);
                edgeCtx.getResourceService().saveResource(tbResource, false);
                return Pair.of(true, tbResource.getId());
            }
        }
        return Pair.of(false, new TbResourceId(UUID.randomUUID()));
    }

    private void deleteSystemResourceIfAlreadyExists(TbResourceId tbResourceId, ResourceType resourceType, String resourceKey) {
        PageDataIterable<TbResource> entityIdsIterator = new PageDataIterable<>(link -> edgeCtx.getResourceService().findAllTenantResources(TenantId.SYS_TENANT_ID, link), 1024);
        for (TbResource resource : entityIdsIterator) {
            if (resource.getResourceType().equals(resourceType) && resource.getResourceKey().equals(resourceKey) && !resource.getId().equals(tbResourceId)) {
                edgeCtx.getResourceService().deleteResource(TenantId.SYS_TENANT_ID, resource.getId(), true);
                break;
            }
        }
    }

    @Override
    public UplinkMsg convertCloudEventToUplink(CloudEvent cloudEvent) {
        TbResourceId tbResourceId = new TbResourceId(cloudEvent.getEntityId());
        switch (cloudEvent.getAction()) {
            case ADDED, UPDATED -> {
                TbResource tbResource = edgeCtx.getResourceService().findResourceById(cloudEvent.getTenantId(), tbResourceId);
                if (tbResource != null) {
                    ObjectNode payload = (ObjectNode) JacksonUtil.valueToTree(tbResource);
                    // The receiver takes the UUID from protobuf; the redundant JSON type differs between peers.
                    payload.remove("id");
                    UUID resourceUuid = tbResourceId.getId();
                    ResourceUpdateMsg resourceUpdateMsg = ResourceUpdateMsg.newBuilder()
                            .setMsgType(getUpdateMsgType(cloudEvent.getAction()))
                            .setIdMSB(resourceUuid.getMostSignificantBits())
                            .setIdLSB(resourceUuid.getLeastSignificantBits())
                            .setEntity(payload.toString())
                            .build();
                    return UplinkMsg.newBuilder()
                            .setUplinkMsgId(EdgeUtils.nextPositiveInt())
                            .addResourceUpdateMsg(resourceUpdateMsg)
                            .build();
                }
            }
        }
        return null;
    }

    @Override
    public CloudEventType getCloudEventType() {
        return CloudEventType.TB_RESOURCE;
    }

}
