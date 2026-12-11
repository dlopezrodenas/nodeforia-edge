// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cloud.config;

import tech.nodeforia.server.common.data.edge.EdgeSettings;
import tech.nodeforia.server.gen.edge.v1.EdgeConfiguration;

public interface EdgeConfigurationHandler {

    EdgeSettings initAndUpdateEdgeSettings(EdgeConfiguration edgeConfiguration) throws Exception;
    boolean setOrUpdateCustomerId(EdgeConfiguration edgeConfiguration);
}
