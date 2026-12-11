// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.actors.calculatedField;

import lombok.Data;
import tech.nodeforia.server.common.data.audit.ActionType;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.msg.MsgType;
import tech.nodeforia.server.common.msg.ToCalculatedFieldSystemMsg;
import tech.nodeforia.server.common.msg.queue.TbCallback;
import tech.nodeforia.server.service.cf.ctx.state.CalculatedFieldCtx;

@Data
public class CalculatedFieldRelationActionMsg implements ToCalculatedFieldSystemMsg {

    private final TenantId tenantId;
    private final EntityId relatedEntityId;
    private final ActionType action;
    private final CalculatedFieldCtx calculatedField;
    private final TbCallback callback;

    public CalculatedFieldRelationActionMsg(TenantId tenantId,
                                            EntityId relatedEntityId, ActionType action,
                                            CalculatedFieldCtx calculatedField,
                                            TbCallback callback) {
        this.tenantId = tenantId;
        this.relatedEntityId = relatedEntityId;
        this.action = action;
        this.calculatedField = calculatedField;
        this.callback = callback;
    }

    @Override
    public MsgType getMsgType() {
        return MsgType.CF_RELATION_ACTION_MSG;
    }

}
