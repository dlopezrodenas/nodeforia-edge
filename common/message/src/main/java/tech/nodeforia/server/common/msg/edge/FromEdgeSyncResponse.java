// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.msg.edge;

import lombok.Data;
import tech.nodeforia.server.common.data.id.EdgeId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.msg.MsgType;

import java.io.Serial;
import java.util.UUID;

@Data
public class FromEdgeSyncResponse implements EdgeSessionMsg {

    @Serial
    private static final long serialVersionUID = -6360890556315667486L;

    private final UUID id;
    private final TenantId tenantId;
    private final EdgeId edgeId;
    private final boolean success;
    private final String error;

    @Override
    public MsgType getMsgType() {
        return MsgType.EDGE_SYNC_RESPONSE_FROM_EDGE_SESSION_MSG;
    }

}
