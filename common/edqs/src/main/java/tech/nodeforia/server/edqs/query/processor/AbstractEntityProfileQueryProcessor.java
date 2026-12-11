// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.edqs.query.processor;

import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.permission.QueryContext;
import tech.nodeforia.server.common.data.query.EntityFilter;
import tech.nodeforia.server.edqs.data.EntityData;
import tech.nodeforia.server.edqs.data.ProfileAwareData;
import tech.nodeforia.server.edqs.query.EdqsQuery;
import tech.nodeforia.server.edqs.repo.TenantRepo;
import tech.nodeforia.server.edqs.util.RepositoryUtils;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

public abstract class AbstractEntityProfileQueryProcessor<T extends EntityFilter> extends AbstractSimpleQueryProcessor<T> {

    private final Set<UUID> entityProfileIds = new HashSet<>();
    private final Pattern pattern;

    public AbstractEntityProfileQueryProcessor(TenantRepo repo, QueryContext ctx, EdqsQuery query, T filter, EntityType entityType) {
        super(repo, ctx, query, filter, entityType);
        var profileNamesSet = new HashSet<>(getProfileNames(this.filter));
        for (EntityData<?> dp : repo.getEntitySet(getProfileEntityType())) {
            if (profileNamesSet.contains(dp.getFields().getName())) {
                entityProfileIds.add(dp.getId());
            }
        }
        pattern = RepositoryUtils.toEntityNameSqlLikePattern(getEntityNameFilter(filter));
    }

    protected abstract String getEntityNameFilter(T filter);

    protected abstract List<String> getProfileNames(T filter);

    protected abstract EntityType getProfileEntityType();

    @Override
    protected boolean matches(EntityData<?> ed) {
        ProfileAwareData<?> profileAwareData = (ProfileAwareData<?>) ed;
        return super.matches(ed) && entityProfileIds.contains(profileAwareData.getFields().getProfileId())
                && (pattern == null || pattern.matcher(profileAwareData.getFields().getName()).matches());
    }

}
