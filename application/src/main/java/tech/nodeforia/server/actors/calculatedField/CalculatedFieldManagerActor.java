// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.actors.calculatedField;

import lombok.extern.slf4j.Slf4j;
import tech.nodeforia.server.actors.ActorSystemContext;
import tech.nodeforia.server.actors.TbActorCtx;
import tech.nodeforia.server.actors.TbActorException;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.msg.CalculatedFieldStatePartitionRestoreMsg;
import tech.nodeforia.server.common.msg.TbActorStopReason;
import tech.nodeforia.server.common.msg.ToCalculatedFieldSystemMsg;
import tech.nodeforia.server.common.msg.cf.CalculatedFieldCacheInitMsg;
import tech.nodeforia.server.common.msg.cf.CalculatedFieldEntityLifecycleMsg;
import tech.nodeforia.server.common.msg.cf.CalculatedFieldPartitionChangeMsg;

/**
 * Created by ashvayka on 15.03.18.
 */
@Slf4j
public class CalculatedFieldManagerActor extends AbstractCalculatedFieldActor {

    private final CalculatedFieldManagerMessageProcessor processor;

    public CalculatedFieldManagerActor(ActorSystemContext systemContext, TenantId tenantId) {
        super(systemContext, tenantId);
        this.processor = new CalculatedFieldManagerMessageProcessor(systemContext, tenantId);
    }

    @Override
    public void init(TbActorCtx ctx) throws TbActorException {
        super.init(ctx);
        log.debug("[{}] Starting CF manager actor.", processor.tenantId);
        try {
            processor.init(ctx);
            log.debug("[{}] CF manager actor started.", processor.tenantId);
        } catch (Exception e) {
            log.warn("[{}] Unknown failure", processor.tenantId, e);
            throw new TbActorException("Failed to initialize manager actor", e);
        }
    }

    @Override
    public void destroy(TbActorStopReason stopReason, Throwable cause) throws TbActorException {
        log.debug("[{}] Stopping CF manager actor.", processor.tenantId);
        processor.stop();
    }

    @Override
    protected boolean doProcessCfMsg(ToCalculatedFieldSystemMsg msg) throws CalculatedFieldException {
        switch (msg.getMsgType()) {
            case CF_PARTITIONS_CHANGE_MSG:
                processor.onPartitionChange((CalculatedFieldPartitionChangeMsg) msg);
                break;
            case CF_CACHE_INIT_MSG:
                processor.onCacheInitMsg((CalculatedFieldCacheInitMsg) msg);
                break;
            case CF_STATE_RESTORE_MSG:
                processor.onStateRestoreMsg((CalculatedFieldStateRestoreMsg) msg);
                break;
            case CF_STATE_PARTITION_RESTORE_MSG:
                processor.onStatePartitionRestoreMsg((CalculatedFieldStatePartitionRestoreMsg) msg);
                break;
            case CF_ENTITY_LIFECYCLE_MSG:
                processor.onEntityLifecycleMsg((CalculatedFieldEntityLifecycleMsg) msg);
                break;
            case CF_ENTITY_ACTION_EVENT_MSG:
                processor.onEntityActionEventMsg((CalculatedFieldEntityActionEventMsg) msg);
                break;
            case CF_TELEMETRY_MSG:
                processor.onTelemetryMsg((CalculatedFieldTelemetryMsg) msg);
                break;
            case CF_LINKED_TELEMETRY_MSG:
                processor.onLinkedTelemetryMsg((CalculatedFieldLinkedTelemetryMsg) msg);
                break;
            default:
                return false;
        }
        return true;
    }

    @Override
    void logProcessingException(Exception e) {
        log.warn("[{}] Processing failure", tenantId, e);
    }

}
