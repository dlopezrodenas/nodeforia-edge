// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.edge.rpc.processor.settings;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.common.data.AdminSettings;
import tech.nodeforia.server.common.data.EdgeUtils;
import tech.nodeforia.server.common.data.edge.EdgeEvent;
import tech.nodeforia.server.common.data.edge.EdgeEventType;
import tech.nodeforia.server.common.data.id.AdminSettingsId;
import tech.nodeforia.server.gen.edge.v1.AdminSettingsUpdateMsg;
import tech.nodeforia.server.gen.edge.v1.DownlinkMsg;
import tech.nodeforia.server.gen.edge.v1.EdgeVersion;
import tech.nodeforia.server.queue.util.TbCoreComponent;
import tech.nodeforia.server.service.edge.rpc.processor.BaseEdgeProcessor;

import java.util.Set;

@Slf4j
@Component
@TbCoreComponent
public class AdminSettingsEdgeProcessor extends BaseEdgeProcessor {

    private static final Set<String> EDGE_SYNCED_SETTINGS_KEYS = Set.of("general", "connectivity");

    @Override
    public DownlinkMsg convertEdgeEventToDownlink(EdgeEvent edgeEvent, EdgeVersion edgeVersion) {
        AdminSettings adminSettings = null;
        if (edgeEvent.getEntityId() != null) {
            AdminSettingsId adminSettingsId = new AdminSettingsId(edgeEvent.getEntityId());
            adminSettings = edgeCtx.getAdminSettingsService().findAdminSettingsById(edgeEvent.getTenantId(), adminSettingsId);
        } else if (edgeEvent.getBody() != null && !edgeEvent.getBody().isEmpty()) {
            // legacy
            adminSettings = JacksonUtil.convertValue(edgeEvent.getBody(), AdminSettings.class);
        }
        if (adminSettings == null) {
            return null;
        }
        if (!EDGE_SYNCED_SETTINGS_KEYS.contains(adminSettings.getKey())) {
            log.trace("Skipping admin settings [{}] sync to edge [{}] - not in the edge allow-list",
                    adminSettings.getKey(), edgeEvent.getEdgeId());
            return null;
        }
        AdminSettingsUpdateMsg msg = AdminSettingsUpdateMsg.newBuilder().setEntity(JacksonUtil.toString(adminSettings)).build();
        return DownlinkMsg.newBuilder()
                .setDownlinkMsgId(EdgeUtils.nextPositiveInt())
                .addAdminSettingsUpdateMsg(msg)
                .build();
    }

    @Override
    public EdgeEventType getEdgeEventType() {
        return EdgeEventType.ADMIN_SETTINGS;
    }

}
