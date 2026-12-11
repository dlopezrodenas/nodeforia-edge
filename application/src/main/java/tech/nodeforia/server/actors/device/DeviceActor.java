// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.actors.device;

import lombok.extern.slf4j.Slf4j;
import tech.nodeforia.server.actors.ActorSystemContext;
import tech.nodeforia.server.actors.TbActorCtx;
import tech.nodeforia.server.actors.TbActorException;
import tech.nodeforia.server.actors.service.ContextAwareActor;
import tech.nodeforia.server.common.data.id.DeviceId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.msg.TbActorMsg;
import tech.nodeforia.server.common.msg.rpc.FromDeviceRpcResponseActorMsg;
import tech.nodeforia.server.common.msg.rpc.RemoveRpcActorMsg;
import tech.nodeforia.server.common.msg.rpc.ToDeviceRpcRequestActorMsg;
import tech.nodeforia.server.common.msg.rule.engine.DeviceAttributesEventNotificationMsg;
import tech.nodeforia.server.common.msg.rule.engine.DeviceEdgeUpdateMsg;
import tech.nodeforia.server.common.msg.rule.engine.DeviceNameOrTypeUpdateMsg;
import tech.nodeforia.server.common.msg.timeout.DeviceActorServerSideRpcTimeoutMsg;
import tech.nodeforia.server.service.transport.msg.TransportToDeviceActorMsgWrapper;

@Slf4j
public class DeviceActor extends ContextAwareActor {

    private final DeviceActorMessageProcessor processor;

    DeviceActor(ActorSystemContext systemContext, TenantId tenantId, DeviceId deviceId) {
        super(systemContext);
        this.processor = new DeviceActorMessageProcessor(systemContext, tenantId, deviceId);
    }

    @Override
    public void init(TbActorCtx ctx) throws TbActorException {
        super.init(ctx);
        log.debug("[{}][{}] Starting device actor.", processor.tenantId, processor.deviceId);
        try {
            processor.init(ctx);
            log.debug("[{}][{}] Device actor started.", processor.tenantId, processor.deviceId);
        } catch (Exception e) {
            log.warn("[{}][{}] Unknown failure", processor.tenantId, processor.deviceId, e);
            throw new TbActorException("Failed to initialize device actor", e);
        }
    }

    @Override
    protected boolean doProcess(TbActorMsg msg) {
        switch (msg.getMsgType()) {
            case TRANSPORT_TO_DEVICE_ACTOR_MSG:
                processor.process((TransportToDeviceActorMsgWrapper) msg);
                break;
            case DEVICE_ATTRIBUTES_UPDATE_TO_DEVICE_ACTOR_MSG:
                processor.processAttributesUpdate((DeviceAttributesEventNotificationMsg) msg);
                break;
            case DEVICE_DELETE_TO_DEVICE_ACTOR_MSG:
                ctx.stop(ctx.getSelf());
                break;
            case DEVICE_CREDENTIALS_UPDATE_TO_DEVICE_ACTOR_MSG:
                processor.processCredentialsUpdate(msg);
                break;
            case DEVICE_NAME_OR_TYPE_UPDATE_TO_DEVICE_ACTOR_MSG:
                processor.processNameOrTypeUpdate((DeviceNameOrTypeUpdateMsg) msg);
                break;
            case DEVICE_RPC_REQUEST_TO_DEVICE_ACTOR_MSG:
                processor.processRpcRequest(ctx, (ToDeviceRpcRequestActorMsg) msg);
                break;
            case DEVICE_RPC_RESPONSE_TO_DEVICE_ACTOR_MSG:
                processor.processRpcResponsesFromEdge((FromDeviceRpcResponseActorMsg) msg);
                break;
            case DEVICE_ACTOR_SERVER_SIDE_RPC_TIMEOUT_MSG:
                processor.processServerSideRpcTimeout((DeviceActorServerSideRpcTimeoutMsg) msg);
                break;
            case SESSION_TIMEOUT_MSG:
                processor.checkSessionsTimeout();
                break;
            case DEVICE_EDGE_UPDATE_TO_DEVICE_ACTOR_MSG:
                processor.processEdgeUpdate((DeviceEdgeUpdateMsg) msg);
                break;
            case REMOVE_RPC_TO_DEVICE_ACTOR_MSG:
                processor.processRemoveRpc((RemoveRpcActorMsg) msg);
                break;
            default:
                return false;
        }
        return true;
    }

}
