// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.ai;

import tech.nodeforia.server.common.data.ai.AiModel;
import tech.nodeforia.server.common.data.id.AiModelId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.dao.ExportableEntityDao;
import tech.nodeforia.server.dao.TenantEntityDao;

import java.util.Optional;
import java.util.Set;

public interface AiModelDao extends TenantEntityDao<AiModel>, ExportableEntityDao<AiModelId, AiModel> {

    Optional<AiModel> findByTenantIdAndId(TenantId tenantId, AiModelId modelId);

    boolean deleteById(TenantId tenantId, AiModelId modelId);

    Set<AiModelId> deleteByTenantId(TenantId tenantId);

    boolean deleteByTenantIdAndId(TenantId tenantId, AiModelId modelId);

}
