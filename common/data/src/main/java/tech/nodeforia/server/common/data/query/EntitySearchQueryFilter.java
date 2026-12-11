// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.query;

import lombok.Data;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.relation.EntitySearchDirection;

@Data
public abstract class EntitySearchQueryFilter implements EntityFilter {

    private AliasEntityId rootEntity;
    private String relationType;
    private EntitySearchDirection direction;
    private int maxLevel;
    private boolean fetchLastLevelOnly;
    private boolean rootStateEntity;
    private AliasEntityId defaultStateEntity;

}
