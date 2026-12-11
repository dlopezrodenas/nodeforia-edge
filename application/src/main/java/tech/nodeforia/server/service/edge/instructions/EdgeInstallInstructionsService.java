// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.edge.instructions;

import jakarta.servlet.http.HttpServletRequest;
import tech.nodeforia.server.common.data.edge.Edge;
import tech.nodeforia.server.common.data.edge.EdgeInstructions;

public interface EdgeInstallInstructionsService {

    EdgeInstructions getInstallInstructions(Edge edge, String installationMethod, HttpServletRequest request);

    void setPlatformEdgeVersion(String version);

}
