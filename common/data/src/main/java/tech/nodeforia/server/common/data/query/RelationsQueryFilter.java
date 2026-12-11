// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.query;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.relation.EntitySearchDirection;
import tech.nodeforia.server.common.data.relation.RelationEntityTypeFilter;

import java.util.List;
import java.util.Set;

@Schema
@Data
public class RelationsQueryFilter implements EntityFilter {

    @Override
    public EntityFilterType getType() {
        return EntityFilterType.RELATIONS_QUERY;
    }

    private AliasEntityId rootEntity;
    @JsonProperty("multiRoot")
    private boolean isMultiRoot;
    private EntityType multiRootEntitiesType;
    private Set<String> multiRootEntityIds;
    private EntitySearchDirection direction;
    private List<RelationEntityTypeFilter> filters;
    private int maxLevel;
    private boolean fetchLastLevelOnly;
    private boolean negate;
    private boolean rootStateEntity;
    private AliasEntityId defaultStateEntity;

}
