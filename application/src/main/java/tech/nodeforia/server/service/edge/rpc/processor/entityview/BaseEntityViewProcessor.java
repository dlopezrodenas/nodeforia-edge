// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.edge.rpc.processor.entityview;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.Pair;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.common.data.EntityView;
import tech.nodeforia.server.common.data.StringUtils;
import tech.nodeforia.server.common.data.asset.Asset;
import tech.nodeforia.server.common.data.edge.Edge;
import tech.nodeforia.server.common.data.id.AssetId;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.EntityViewId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.msg.TbMsgType;
import tech.nodeforia.server.exception.DataValidationException;
import tech.nodeforia.server.dao.service.DataValidator;
import tech.nodeforia.server.gen.edge.v1.EntityViewUpdateMsg;
import tech.nodeforia.server.service.edge.rpc.processor.BaseEdgeProcessor;

@Slf4j
public abstract class BaseEntityViewProcessor extends BaseEdgeProcessor {

    @Autowired
    private DataValidator<EntityView> entityViewValidator;

    protected Pair<Boolean, Boolean> saveOrUpdateEntityView(TenantId tenantId, EntityViewId entityViewId, EntityViewUpdateMsg entityViewUpdateMsg) {
        boolean created = false;
        boolean entityViewNameUpdated = false;
        EntityView entityView = JacksonUtil.fromString(entityViewUpdateMsg.getEntity(), EntityView.class, true);
        if (entityView == null) {
            throw new RuntimeException("[{" + tenantId + "}] entityViewUpdateMsg {" + entityViewUpdateMsg + "} cannot be converted to entity view");
        }
        EntityView entityViewById = findTenantEntity(tenantId, entityViewId);
        entityView.setTenantId(tenantId);
        if (entityView.getEntityId() == null || !isTenantEntity(tenantId, entityView.getEntityId())) {
            throw new DataValidationException("Entity view is referencing to non-existent entity!");
        }
        if (entityViewById == null) {
            created = true;
            entityView.setId(null);
        } else {
            entityView.setId(entityViewId);
        }
        if (isSaveRequired(entityViewById, entityView)) {
            entityViewNameUpdated = updateEntityViewNameIfDuplicateExists(tenantId, entityViewId, entityView);
            setCustomerId(tenantId, created ? null : entityViewById.getCustomerId(), entityView, entityViewUpdateMsg);

            entityViewValidator.validate(entityView, EntityView::getTenantId);
            if (created) {
                entityView.setId(entityViewId);
            }
            edgeCtx.getEntityViewService().saveEntityView(entityView, false);
        }
        return Pair.of(created, entityViewNameUpdated);
    }

    private boolean updateEntityViewNameIfDuplicateExists(TenantId tenantId, EntityViewId entityViewId, EntityView entityView) {
        EntityView entityViewByName = edgeCtx.getEntityViewService().findEntityViewByTenantIdAndName(tenantId, entityView.getName());

        return generateUniqueNameIfDuplicateExists(tenantId, entityViewId, entityView, entityViewByName).map(uniqueName -> {
            entityView.setName(uniqueName);
            return true;
        }).orElse(false);
    }

    protected abstract void setCustomerId(TenantId tenantId, CustomerId customerId, EntityView entityView, EntityViewUpdateMsg entityViewUpdateMsg);

    protected void deleteEntityView(TenantId tenantId, EntityViewId entityViewId) {
        deleteEntityView(tenantId, null, entityViewId);
    }

    protected void deleteEntityView(TenantId tenantId, Edge edge, EntityViewId entityViewId) {
        EntityView entityViewById = edgeCtx.getEntityViewService().findEntityViewById(tenantId, entityViewId);
        if (entityViewById != null && tenantId.equals(entityViewById.getTenantId())) {
            edgeCtx.getEntityViewService().deleteEntityView(tenantId, entityViewId);
            pushEntityEventToRuleEngine(tenantId, edge, entityViewById, TbMsgType.ENTITY_DELETED);
        }
    }
}
