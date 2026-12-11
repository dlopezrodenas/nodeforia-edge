// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.ai;

import com.google.common.util.concurrent.FluentFuture;
import tech.nodeforia.server.common.data.ai.AiModel;
import tech.nodeforia.server.common.data.id.AiModelId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.PageLink;
import tech.nodeforia.server.dao.entity.EntityDaoService;

import java.util.Optional;

public interface AiModelService extends EntityDaoService {

    AiModel save(AiModel model);

    AiModel save(AiModel model, boolean doValidate);

    Optional<AiModel> findAiModelById(TenantId tenantId, AiModelId modelId);

    PageData<AiModel> findAiModelsByTenantId(TenantId tenantId, PageLink pageLink);

    Optional<AiModel> findAiModelByTenantIdAndId(TenantId tenantId, AiModelId modelId);

    FluentFuture<Optional<AiModel>> findAiModelByTenantIdAndIdAsync(TenantId tenantId, AiModelId modelId);

    Optional<AiModel> findAiModelByTenantIdAndName(TenantId tenantId, String name);

    boolean deleteByTenantIdAndId(TenantId tenantId, AiModelId modelId);

}
