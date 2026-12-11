// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.msg.rpc;

import lombok.Data;
import tech.nodeforia.server.common.data.id.DeviceId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.msg.MsgType;
import tech.nodeforia.server.common.msg.ToDeviceActorNotificationMsg;

@Data
public class FromDeviceRpcResponseActorMsg implements ToDeviceActorNotificationMsg {

    private static final long serialVersionUID = -6648120137236354987L;

    private final Integer requestId;
    private final TenantId tenantId;
    private final DeviceId deviceId;
    private final FromDeviceRpcResponse msg;

    @Override
    public MsgType getMsgType() {
        return MsgType.DEVICE_RPC_RESPONSE_TO_DEVICE_ACTOR_MSG;
    }
}
