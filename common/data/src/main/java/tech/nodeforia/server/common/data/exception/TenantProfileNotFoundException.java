// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.exception;

import lombok.Getter;
import tech.nodeforia.server.common.data.id.TenantId;

public class TenantProfileNotFoundException extends RuntimeException {

    @Getter
    private final TenantId tenantId;

    public TenantProfileNotFoundException(TenantId tenantId) {
        super("Profile for tenant with id " + tenantId + " not found");
        this.tenantId = tenantId;
    }

}
