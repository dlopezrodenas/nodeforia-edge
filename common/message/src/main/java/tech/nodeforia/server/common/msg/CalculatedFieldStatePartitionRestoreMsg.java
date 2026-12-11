// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.msg;

import lombok.Data;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.msg.queue.TopicPartitionInfo;

@Data
public class CalculatedFieldStatePartitionRestoreMsg implements ToCalculatedFieldSystemMsg {

    private final TopicPartitionInfo partition;

    @Override
    public TenantId getTenantId() {
        return TenantId.SYS_TENANT_ID;
    }

    @Override
    public MsgType getMsgType() {
        return MsgType.CF_STATE_PARTITION_RESTORE_MSG;
    }

}
