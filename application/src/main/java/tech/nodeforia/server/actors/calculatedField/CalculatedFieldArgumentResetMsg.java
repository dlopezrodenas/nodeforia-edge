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
public class CalculatedFieldArgumentResetMsg implements ToCalculatedFieldSystemMsg {

    private final TenantId tenantId;
    private final CalculatedFieldCtx ctx;
    private final CalculatedFieldEventType eventType;
    private final TbCallback callback;

    @Override
    public MsgType getMsgType() {
        return MsgType.CF_ARGUMENT_RESET_MSG;
    }

}
