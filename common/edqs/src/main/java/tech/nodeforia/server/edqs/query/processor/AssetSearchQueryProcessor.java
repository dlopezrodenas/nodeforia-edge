// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.edqs.query.processor;

import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.permission.QueryContext;
import tech.nodeforia.server.common.data.query.AssetSearchQueryFilter;
import tech.nodeforia.server.common.data.util.CollectionsUtil;
import tech.nodeforia.server.edqs.data.EntityData;
import tech.nodeforia.server.edqs.data.ProfileAwareData;
import tech.nodeforia.server.edqs.data.RelationInfo;
import tech.nodeforia.server.edqs.query.EdqsQuery;
import tech.nodeforia.server.edqs.repo.TenantRepo;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class AssetSearchQueryProcessor extends AbstractEntitySearchQueryProcessor<AssetSearchQueryFilter> {

    private final Set<UUID> entityProfileIds = new HashSet<>();

    public AssetSearchQueryProcessor(TenantRepo repo, QueryContext ctx, EdqsQuery query) {
        super(repo, ctx, query, (AssetSearchQueryFilter) query.getEntityFilter());
        if (CollectionsUtil.isNotEmpty(filter.getAssetTypes())) {
            var profileNamesSet = new HashSet<>(this.filter.getAssetTypes());
            for (EntityData<?> dp : repo.getEntitySet(EntityType.ASSET_PROFILE)) {
                if (profileNamesSet.contains(dp.getFields().getName())) {
                    entityProfileIds.add(dp.getId());
                }
            }
        }
    }

    @Override
    public EntityType getEntityType() {
        return EntityType.ASSET;
    }

    @Override
    protected boolean check(RelationInfo relationInfo) {
        return super.check(relationInfo) &&
                (entityProfileIds.isEmpty() || entityProfileIds.contains(((ProfileAwareData<?>) relationInfo.getTarget()).getFields().getProfileId()));
    }

}
