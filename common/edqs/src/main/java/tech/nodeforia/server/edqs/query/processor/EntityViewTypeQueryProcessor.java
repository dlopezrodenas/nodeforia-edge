// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.edqs.query.processor;

import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.permission.QueryContext;
import tech.nodeforia.server.common.data.query.EntityViewTypeFilter;
import tech.nodeforia.server.edqs.query.EdqsQuery;
import tech.nodeforia.server.edqs.repo.TenantRepo;

import java.util.List;

public class EntityViewTypeQueryProcessor extends AbstractEntityProfileNameQueryProcessor<EntityViewTypeFilter> {

    public EntityViewTypeQueryProcessor(TenantRepo repo, QueryContext ctx, EdqsQuery query) {
        super(repo, ctx, query, (EntityViewTypeFilter) query.getEntityFilter(), EntityType.ENTITY_VIEW);
    }

    @Override
    protected String getEntityNameFilter(EntityViewTypeFilter filter) {
        return filter.getEntityViewNameFilter();
    }

    @Override
    protected List<String> getProfileNames(EntityViewTypeFilter filter) {
        return filter.getEntityViewTypes();
    }

}
