// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.edqs.query.processor;

import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.permission.QueryContext;
import tech.nodeforia.server.common.data.query.EdgeTypeFilter;
import tech.nodeforia.server.edqs.query.EdqsQuery;
import tech.nodeforia.server.edqs.repo.TenantRepo;

import java.util.List;

public class EdgeTypeQueryProcessor extends AbstractEntityProfileNameQueryProcessor<EdgeTypeFilter> {

    public EdgeTypeQueryProcessor(TenantRepo repo, QueryContext ctx, EdqsQuery query) {
        super(repo, ctx, query, (EdgeTypeFilter) query.getEntityFilter(), EntityType.EDGE);
    }

    @Override
    protected String getEntityNameFilter(EdgeTypeFilter filter) {
        return filter.getEdgeNameFilter();
    }

    @Override
    protected List<String> getProfileNames(EdgeTypeFilter filter) {
        return filter.getEdgeTypes();
    }

}
