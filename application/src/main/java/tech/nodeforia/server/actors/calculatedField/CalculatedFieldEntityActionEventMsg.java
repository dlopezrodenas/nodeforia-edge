// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.actors.calculatedField;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Builder;
import lombok.Data;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.common.data.audit.ActionType;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.msg.MsgType;
import tech.nodeforia.server.common.msg.ToCalculatedFieldSystemMsg;
import tech.nodeforia.server.common.msg.queue.TbCallback;
import tech.nodeforia.server.common.util.ProtoUtils;
import tech.nodeforia.server.gen.transport.TransportProtos.EntityActionEventProto;

@Data
@Builder
public class CalculatedFieldEntityActionEventMsg implements ToCalculatedFieldSystemMsg {

    private final TenantId tenantId;
    private final EntityId entityId;
    private final JsonNode entity;
    private final ActionType action;
    private final TbCallback callback;

    public static CalculatedFieldEntityActionEventMsg fromProto(EntityActionEventProto proto,
                                                                TbCallback callback) {
        return CalculatedFieldEntityActionEventMsg.builder()
                .tenantId((TenantId) ProtoUtils.fromProto(proto.getTenantId()))
                .entityId(ProtoUtils.fromProto(proto.getEntityId()))
                .entity(JacksonUtil.toJsonNode(proto.getEntity()))
                .action(ActionType.valueOf(proto.getAction()))
                .callback(callback)
                .build();
    }

    @Override
    public MsgType getMsgType() {
        return MsgType.CF_ENTITY_ACTION_EVENT_MSG;
    }

}
