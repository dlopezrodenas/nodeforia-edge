// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.actors.calculatedField;

import lombok.Data;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.msg.MsgType;
import tech.nodeforia.server.common.msg.ToCalculatedFieldSystemMsg;
import tech.nodeforia.server.common.msg.queue.TbCallback;
import tech.nodeforia.server.gen.transport.TransportProtos.CalculatedFieldTelemetryMsgProto;
import tech.nodeforia.server.service.cf.ctx.state.CalculatedFieldCtx;

import java.util.List;

@Data
public class EntityCalculatedFieldTelemetryMsg implements ToCalculatedFieldSystemMsg {

    private final TenantId tenantId;
    private final EntityId entityId;
    private final CalculatedFieldTelemetryMsgProto proto;
    // Both lists are effectively immutable in CalculatedFieldManagerMessageProcessor and must stay so.
    private final List<CalculatedFieldCtx> entityIdFields;
    private final List<CalculatedFieldCtx> profileIdFields;
    private final TbCallback callback;

    public EntityCalculatedFieldTelemetryMsg(CalculatedFieldTelemetryMsg msg,
                                             List<CalculatedFieldCtx> entityIdFields,
                                             List<CalculatedFieldCtx> profileIdFields,
                                             TbCallback callback) {
        this.tenantId = msg.getTenantId();
        this.entityId = msg.getEntityId();
        this.proto = msg.getProto();
        this.entityIdFields = entityIdFields;
        this.profileIdFields = profileIdFields;
        this.callback = callback;
    }

    @Override
    public MsgType getMsgType() {
        return MsgType.CF_ENTITY_TELEMETRY_MSG;
    }
}
