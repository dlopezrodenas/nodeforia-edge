// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.solutions.data.definition;

import lombok.Data;
import tech.nodeforia.server.common.data.EntityType;

@Data
public class TenantDefinition extends BaseEntityDefinition {

    @Override
    public EntityType getEntityType() {
        return EntityType.TENANT;
    }

}
