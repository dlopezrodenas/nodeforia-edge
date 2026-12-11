// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.edqs.query.processor;

import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.permission.QueryContext;
import tech.nodeforia.server.common.data.query.EntityViewSearchQueryFilter;
import tech.nodeforia.server.edqs.data.EntityData;
import tech.nodeforia.server.edqs.data.RelationInfo;
import tech.nodeforia.server.edqs.query.EdqsQuery;
import tech.nodeforia.server.edqs.repo.TenantRepo;

public class EntityViewSearchQueryProcessor extends AbstractEntitySearchQueryProcessor<EntityViewSearchQueryFilter> {

    public EntityViewSearchQueryProcessor(TenantRepo repo, QueryContext ctx, EdqsQuery query) {
        super(repo, ctx, query, (EntityViewSearchQueryFilter) query.getEntityFilter());
    }

    @Override
    public EntityType getEntityType() {
        return EntityType.ENTITY_VIEW;
    }

    @Override
    protected boolean check(RelationInfo relationInfo) {
        EntityData<?> ed = relationInfo.getTarget();
        return super.check(relationInfo) &&
                (filter.getEntityViewTypes() == null || filter.getEntityViewTypes().contains(ed.getFields().getType()));
    }

}
