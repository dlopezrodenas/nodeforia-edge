// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.exception;

import lombok.Getter;
import tech.nodeforia.server.common.data.id.TenantId;

public class TenantNotFoundException extends RuntimeException {

    @Getter
    private final TenantId tenantId;

    public TenantNotFoundException(TenantId tenantId) {
        super("Tenant with id " + tenantId + " not found");
        this.tenantId = tenantId;
    }

}
