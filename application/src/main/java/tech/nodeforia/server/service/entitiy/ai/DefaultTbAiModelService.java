// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.entitiy.ai;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.ai.AiModel;
import tech.nodeforia.server.common.data.audit.ActionType;
import tech.nodeforia.server.dao.ai.AiModelService;
import tech.nodeforia.server.queue.util.TbCoreComponent;
import tech.nodeforia.server.service.entitiy.AbstractTbEntityService;

import static java.util.Objects.requireNonNullElseGet;

@Service
@TbCoreComponent
@RequiredArgsConstructor
class DefaultTbAiModelService extends AbstractTbEntityService implements TbAiModelService {

    private final AiModelService aiModelService;

    @Override
    public AiModel save(AiModel model, User user) {
        var actionType = model.getId() == null ? ActionType.ADDED : ActionType.UPDATED;

        var tenantId = user.getTenantId();
        model.setTenantId(tenantId);

        AiModel savedModel;
        try {
            savedModel = aiModelService.save(model);
            autoCommit(user, savedModel.getId());
        } catch (Exception e) {
            logEntityActionService.logEntityAction(tenantId, requireNonNullElseGet(model.getId(), () -> emptyId(EntityType.AI_MODEL)), model, actionType, user, e);
            throw e;
        }

        logEntityActionService.logEntityAction(tenantId, savedModel.getId(), savedModel, actionType, user);

        return savedModel;
    }

    @Override
    public boolean delete(AiModel model, User user) {
        var actionType = ActionType.DELETED;

        var tenantId = user.getTenantId();
        var modelId = model.getId();

        boolean deleted;
        try {
            deleted = aiModelService.deleteByTenantIdAndId(tenantId, modelId);
        } catch (Exception e) {
            logEntityActionService.logEntityAction(tenantId, modelId, model, actionType, user, e, modelId.toString());
            throw e;
        }

        if (deleted) {
            logEntityActionService.logEntityAction(tenantId, modelId, model, actionType, user, modelId.toString());
        }

        return deleted;
    }

}
