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

@Data
public class CalculatedFieldEntityDeleteMsg implements ToCalculatedFieldSystemMsg {

    private final TenantId tenantId;
    private final EntityId entityId;
    private final TbCallback callback;

    public CalculatedFieldEntityDeleteMsg(TenantId tenantId,
                                          EntityId entityId,
                                          TbCallback callback) {
        this.tenantId = tenantId;
        this.entityId = entityId;
        this.callback = callback;
    }

    @Override
    public MsgType getMsgType() {
        return MsgType.CF_ENTITY_DELETE_MSG;
    }
}
