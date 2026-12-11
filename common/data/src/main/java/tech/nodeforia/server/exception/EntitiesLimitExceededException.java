// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.exception;

import lombok.Getter;
import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.id.TenantId;

public class EntitiesLimitExceededException extends DataValidationException {

    @Getter
    private final TenantId tenantId;
    @Getter
    private final EntityType entityType;

    @Getter
    private final long limit;

    public EntitiesLimitExceededException(TenantId tenantId, EntityType entityType, long limit) {
        super(entityType.getNormalName() + "s limit reached");
        this.tenantId = tenantId;
        this.entityType = entityType;
        this.limit = limit;
    }

}
