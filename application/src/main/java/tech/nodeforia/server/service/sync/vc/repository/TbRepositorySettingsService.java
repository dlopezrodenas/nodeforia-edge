// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.sync.vc.repository;

import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.sync.vc.RepositorySettings;

public interface TbRepositorySettingsService {

    RepositorySettings restore(TenantId tenantId, RepositorySettings versionControlSettings);

    RepositorySettings get(TenantId tenantId);

    RepositorySettings save(TenantId tenantId, RepositorySettings versionControlSettings);

    boolean delete(TenantId tenantId);

}
