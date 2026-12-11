// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.msg.cf;

import lombok.Data;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.msg.MsgType;
import tech.nodeforia.server.common.msg.ToCalculatedFieldSystemMsg;

@Data
public class CalculatedFieldCacheInitMsg implements ToCalculatedFieldSystemMsg {

    private final TenantId tenantId;

    @Override
    public MsgType getMsgType() {
        return MsgType.CF_CACHE_INIT_MSG;
    }

}
