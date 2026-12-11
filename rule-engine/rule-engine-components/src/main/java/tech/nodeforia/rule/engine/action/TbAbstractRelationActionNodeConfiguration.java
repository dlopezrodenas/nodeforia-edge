// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.rule.engine.action;

import lombok.Data;
import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.relation.EntitySearchDirection;

@Data
public abstract class TbAbstractRelationActionNodeConfiguration {

    private EntitySearchDirection direction;
    private String relationType;

    private EntityType entityType;
    private String entityNamePattern;
    private String entityTypePattern;

}
