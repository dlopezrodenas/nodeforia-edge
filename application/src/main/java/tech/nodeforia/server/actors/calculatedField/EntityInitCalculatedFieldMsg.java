// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.actors.calculatedField;

import lombok.Data;
import tech.nodeforia.server.common.data.cf.CalculatedFieldEventType;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.msg.MsgType;
import tech.nodeforia.server.common.msg.ToCalculatedFieldSystemMsg;
import tech.nodeforia.server.common.msg.queue.TbCallback;
import tech.nodeforia.server.service.cf.ctx.state.CalculatedFieldCtx;

@Data
public class EntityInitCalculatedFieldMsg implements ToCalculatedFieldSystemMsg {

    private final TenantId tenantId;
    private final CalculatedFieldCtx ctx;
    private final StateAction stateAction;
    private final CalculatedFieldEventType eventType;
    private final TbCallback callback;

    @Override
    public MsgType getMsgType() {
        return MsgType.CF_ENTITY_INIT_CF_MSG;
    }

    public enum StateAction {
        INIT,
        REINIT,
        RECREATE,
        REPROCESS,
        REFRESH_CTX
    }
}
