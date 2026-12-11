// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.edge.instructions;

import tech.nodeforia.server.common.data.EdgeUpgradeInfo;
import tech.nodeforia.server.common.data.edge.EdgeInstructions;
import tech.nodeforia.server.common.data.id.EdgeId;
import tech.nodeforia.server.common.data.id.TenantId;

import java.util.Map;

public interface EdgeUpgradeInstructionsService {

    EdgeInstructions getUpgradeInstructions(String edgeVersion, String upgradeMethod);

    void updateInstructionMap(Map<String, EdgeUpgradeInfo> upgradeVersions);

    void setPlatformEdgeVersion(String version);

    boolean isUpgradeAvailable(TenantId tenantId, EdgeId edgeId) throws Exception;

}
