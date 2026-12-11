// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.iot_hub;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;
import tech.nodeforia.server.common.data.id.DashboardId;
import tech.nodeforia.server.common.data.id.EntityId;

import java.util.List;
import java.util.Map;

@Data
public class DeviceInstalledItemDescriptor implements IotHubInstalledItemDescriptor {

    private List<EntityId> createdEntityIds;
    private DashboardId dashboardId;
    private String selectedInstallMethod;
    private Map<String, JsonNode> installState;

}
