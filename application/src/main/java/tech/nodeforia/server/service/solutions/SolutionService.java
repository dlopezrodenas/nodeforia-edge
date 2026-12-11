// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.solutions;

import jakarta.servlet.http.HttpServletRequest;
import tech.nodeforia.server.common.data.exception.ThingsboardException;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.iot_hub.SolutionTemplateInstalledItemDescriptor;
import tech.nodeforia.server.service.security.model.SecurityUser;
import tech.nodeforia.server.service.solutions.data.solution.SolutionInstallResponse;

import java.util.List;

public interface SolutionService {

    SolutionInstallResponse installSolution(SecurityUser user, TenantId tenantId, byte[] zipData, HttpServletRequest request) throws Exception;

    void deleteSolution(TenantId tenantId, SolutionTemplateInstalledItemDescriptor descriptor, SecurityUser user) throws ThingsboardException;

}
