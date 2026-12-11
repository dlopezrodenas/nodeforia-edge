// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.solutions.data.definition;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.relation.EntitySearchDirection;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RelationDefinition {

    private EntityType entityType;
    private String entityName;
    private EntitySearchDirection direction;
    private String type;

}
