// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.solutions.data.definition;

import lombok.AllArgsConstructor;
import lombok.Data;
import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.id.EntityId;

@Data
@AllArgsConstructor
public class EntitySearchKey {

    private final EntityId ownerId;
    private final EntityType entityType;
    private final String entityName;

}
