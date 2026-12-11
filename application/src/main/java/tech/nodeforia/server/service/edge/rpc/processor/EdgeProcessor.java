// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.edge.rpc.processor;

import com.google.common.util.concurrent.ListenableFuture;
import tech.nodeforia.server.common.data.cloud.CloudEvent;
import tech.nodeforia.server.common.data.cloud.CloudEventType;
import tech.nodeforia.server.common.data.edge.EdgeEvent;
import tech.nodeforia.server.common.data.edge.EdgeEventType;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.gen.edge.v1.DownlinkMsg;
import tech.nodeforia.server.gen.edge.v1.UplinkMsg;
import tech.nodeforia.server.gen.edge.v1.EdgeVersion;
import tech.nodeforia.server.gen.edge.v1.UplinkMsg;
import tech.nodeforia.server.gen.transport.TransportProtos;

public interface EdgeProcessor {

    ListenableFuture<Void> processEntityNotification(TenantId tenantId, TransportProtos.EdgeNotificationMsgProto msg);

    default DownlinkMsg convertEdgeEventToDownlink(EdgeEvent edgeEvent, EdgeVersion edgeVersion) {
        return null;
    }

    default EdgeEventType getEdgeEventType() {
        return null;
    }

    // Edge-only:
    default UplinkMsg convertCloudEventToUplink(CloudEvent cloudEvent) {
        return null;
    }

    default CloudEventType getCloudEventType() {
        return null;
    }
    // ... Edge

}
