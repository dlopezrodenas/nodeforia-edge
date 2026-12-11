// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.msg.cf;

import lombok.Data;
import tech.nodeforia.server.common.data.cf.CalculatedField;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.msg.MsgType;
import tech.nodeforia.server.common.msg.ToCalculatedFieldSystemMsg;

import java.util.Set;

@Data
public class CalculatedFieldPartitionChangeMsg implements ToCalculatedFieldSystemMsg {

    @Override
    public TenantId getTenantId() {
        return TenantId.SYS_TENANT_ID;
    }

    @Override
    public MsgType getMsgType() {
        return MsgType.CF_PARTITIONS_CHANGE_MSG;
    }
}
