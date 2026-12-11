// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.edge.rpc.processor.apikey;

import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tech.nodeforia.server.common.data.EdgeUtils;
import tech.nodeforia.server.common.data.edge.Edge;
import tech.nodeforia.server.common.data.edge.EdgeEvent;
import tech.nodeforia.server.common.data.edge.EdgeEventType;
import tech.nodeforia.server.common.data.id.ApiKeyId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.msg.TbMsgType;
import tech.nodeforia.server.common.data.pat.ApiKey;
import tech.nodeforia.server.exception.DataValidationException;
import tech.nodeforia.server.gen.edge.v1.ApiKeyUpdateMsg;
import tech.nodeforia.server.gen.edge.v1.DownlinkMsg;
import tech.nodeforia.server.gen.edge.v1.EdgeVersion;
import tech.nodeforia.server.gen.edge.v1.UpdateMsgType;
import tech.nodeforia.server.queue.util.TbCoreComponent;
import tech.nodeforia.server.service.edge.EdgeMsgConstructorUtils;

import java.util.UUID;

@Slf4j
@Component
@TbCoreComponent
public class ApiKeyEdgeProcessor extends BaseApiKeyProcessor implements ApiKeyProcessor {

    @Override
    public ListenableFuture<Void> processApiKeyMsgFromEdge(TenantId tenantId, Edge edge, ApiKeyUpdateMsg apiKeyUpdateMsg) {
        ApiKeyId apiKeyId = new ApiKeyId(new UUID(apiKeyUpdateMsg.getIdMSB(), apiKeyUpdateMsg.getIdLSB()));
        try {
            edgeSynchronizationManager.getEdgeId().set(edge.getId());

            return switch (apiKeyUpdateMsg.getMsgType()) {
                case ENTITY_CREATED_RPC_MESSAGE, ENTITY_UPDATED_RPC_MESSAGE -> {
                    boolean created = saveOrUpdateApiKey(tenantId, apiKeyId, apiKeyUpdateMsg);
                    if (created) {
                        ApiKey apiKey = edgeCtx.getApiKeyService().findApiKeyById(tenantId, apiKeyId);
                        if (apiKey != null) {
                            pushEntityEventToRuleEngine(tenantId, edge, apiKey, TbMsgType.ENTITY_CREATED);
                        }
                    }
                    yield Futures.immediateFuture(null);
                }
                case ENTITY_DELETED_RPC_MESSAGE -> {
                    deleteApiKey(tenantId, edge, apiKeyId);
                    yield Futures.immediateFuture(null);
                }
                default -> handleUnsupportedMsgType(apiKeyUpdateMsg.getMsgType());
            };
        } catch (DataValidationException e) {
            return Futures.immediateFailedFuture(e);
        } finally {
            edgeSynchronizationManager.getEdgeId().remove();
        }
    }

    @Override
    public DownlinkMsg convertEdgeEventToDownlink(EdgeEvent edgeEvent, EdgeVersion edgeVersion) {
        ApiKeyId apiKeyId = new ApiKeyId(edgeEvent.getEntityId());
        switch (edgeEvent.getAction()) {
            case ADDED, UPDATED -> {
                ApiKey apiKey = edgeCtx.getApiKeyService().findApiKeyById(edgeEvent.getTenantId(), apiKeyId);
                if (apiKey != null) {
                    UpdateMsgType msgType = getUpdateMsgType(edgeEvent.getAction());
                    ApiKeyUpdateMsg apiKeyUpdateMsg = EdgeMsgConstructorUtils.constructApiKeyUpdatedMsg(msgType, apiKey);
                    return DownlinkMsg.newBuilder()
                            .setDownlinkMsgId(EdgeUtils.nextPositiveInt())
                            .addApiKeyUpdateMsg(apiKeyUpdateMsg)
                            .build();
                }
            }
            case DELETED -> {
                ApiKeyUpdateMsg apiKeyUpdateMsg = EdgeMsgConstructorUtils.constructApiKeyDeleteMsg(apiKeyId);
                return DownlinkMsg.newBuilder()
                        .setDownlinkMsgId(EdgeUtils.nextPositiveInt())
                        .addApiKeyUpdateMsg(apiKeyUpdateMsg)
                        .build();
            }
        }
        return null;
    }

    @Override
    public EdgeEventType getEdgeEventType() {
        return EdgeEventType.API_KEY;
    }
}
