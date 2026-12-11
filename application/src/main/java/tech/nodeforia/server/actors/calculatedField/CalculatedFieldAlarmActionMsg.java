// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.actors.calculatedField;

import lombok.Builder;
import lombok.Data;
import tech.nodeforia.server.common.data.alarm.Alarm;
import tech.nodeforia.server.common.data.audit.ActionType;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.msg.MsgType;
import tech.nodeforia.server.common.msg.ToCalculatedFieldSystemMsg;
import tech.nodeforia.server.common.msg.queue.TbCallback;

@Data
@Builder
public class CalculatedFieldAlarmActionMsg implements ToCalculatedFieldSystemMsg {

    private final TenantId tenantId;
    private final Alarm alarm;
    private final ActionType action;
    private final TbCallback callback;

    @Override
    public MsgType getMsgType() {
        return MsgType.CF_ALARM_ACTION_MSG;
    }

}
