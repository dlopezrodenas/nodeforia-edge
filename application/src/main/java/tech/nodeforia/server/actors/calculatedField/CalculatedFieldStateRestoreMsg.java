// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.actors.calculatedField;

import lombok.Data;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.msg.MsgType;
import tech.nodeforia.server.common.msg.ToCalculatedFieldSystemMsg;
import tech.nodeforia.server.common.msg.queue.TbCallback;
import tech.nodeforia.server.common.msg.queue.TopicPartitionInfo;
import tech.nodeforia.server.service.cf.ctx.CalculatedFieldEntityCtxId;
import tech.nodeforia.server.service.cf.ctx.state.CalculatedFieldCtx;
import tech.nodeforia.server.service.cf.ctx.state.CalculatedFieldState;

@Data
public class CalculatedFieldStateRestoreMsg implements ToCalculatedFieldSystemMsg {

    private final CalculatedFieldEntityCtxId id;
    private final CalculatedFieldState state;
    private final TopicPartitionInfo partition;
    private final TbCallback callback;
    private CalculatedFieldCtx ctx;

    @Override
    public MsgType getMsgType() {
        return MsgType.CF_STATE_RESTORE_MSG;
    }

    @Override
    public TenantId getTenantId() {
        return id.tenantId();
    }

}
