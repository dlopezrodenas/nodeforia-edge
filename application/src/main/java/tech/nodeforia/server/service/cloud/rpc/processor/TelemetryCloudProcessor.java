// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cloud.rpc.processor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tech.nodeforia.server.common.data.DataConstants;
import tech.nodeforia.server.common.data.EdgeUtils;
import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.cloud.CloudEvent;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.EntityIdFactory;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.gen.edge.v1.AttributesRequestMsg;
import tech.nodeforia.server.gen.edge.v1.EntityDataProto;
import tech.nodeforia.server.gen.edge.v1.UplinkMsg;
import tech.nodeforia.server.queue.util.TbCoreComponent;
import tech.nodeforia.server.service.edge.rpc.processor.telemetry.BaseTelemetryProcessor;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@TbCoreComponent
public class TelemetryCloudProcessor extends BaseTelemetryProcessor {

    @Override
    protected String getMsgSourceKey() {
        return DataConstants.CLOUD_MSG_SOURCE;
    }

    public UplinkMsg convertTelemetryEventToUplink(TenantId tenantId, CloudEvent cloudEvent) {
        log.trace("Executing convertTelemetryEventToUplink, cloudEvent [{}]", cloudEvent);
        EntityType entityType = EntityType.valueOf(cloudEvent.getType().name());
        EntityDataProto entityDataProto = convertTelemetryEventToEntityDataProto(
                tenantId, entityType, cloudEvent.getEntityId(),
                cloudEvent.getAction(), cloudEvent.getEntityBody());
        return UplinkMsg.newBuilder()
                .setUplinkMsgId(EdgeUtils.nextPositiveInt())
                .addEntityData(entityDataProto)
                .build();
    }

    public UplinkMsg convertAttributesRequestEventToUplink(CloudEvent cloudEvent) {
        log.trace("Executing convertAttributesRequestEventToUplink, cloudEvent [{}]", cloudEvent);
        EntityId entityId = EntityIdFactory.getByCloudEventTypeAndUuid(cloudEvent.getType(), cloudEvent.getEntityId());
        try {
            List<AttributesRequestMsg> allAttributesRequestMsg = new ArrayList<>();
            AttributesRequestMsg serverAttributesRequestMsg = AttributesRequestMsg.newBuilder()
                    .setEntityIdMSB(entityId.getId().getMostSignificantBits())
                    .setEntityIdLSB(entityId.getId().getLeastSignificantBits())
                    .setEntityType(entityId.getEntityType().name())
                    .setScope(DataConstants.SERVER_SCOPE)
                    .build();
            allAttributesRequestMsg.add(serverAttributesRequestMsg);
            if (EntityType.DEVICE.equals(entityId.getEntityType())) {
                AttributesRequestMsg sharedAttributesRequestMsg = AttributesRequestMsg.newBuilder()
                        .setEntityIdMSB(entityId.getId().getMostSignificantBits())
                        .setEntityIdLSB(entityId.getId().getLeastSignificantBits())
                        .setEntityType(entityId.getEntityType().name())
                        .setScope(DataConstants.SHARED_SCOPE)
                        .build();
                allAttributesRequestMsg.add(sharedAttributesRequestMsg);
            }
            UplinkMsg.Builder builder = UplinkMsg.newBuilder()
                    .setUplinkMsgId(EdgeUtils.nextPositiveInt())
                    .addAllAttributesRequestMsg(allAttributesRequestMsg);
            return builder.build();
        } catch (Exception e) {
            log.warn("Can't send attribute request msg, entityId [{}], body [{}]", cloudEvent.getEntityId(), cloudEvent.getEntityBody(), e);
            return null;
        }
    }

}
