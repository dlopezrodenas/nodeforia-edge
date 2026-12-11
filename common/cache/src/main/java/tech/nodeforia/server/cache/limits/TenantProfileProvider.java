// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.cache.limits;

import tech.nodeforia.server.common.data.TenantProfile;
import tech.nodeforia.server.common.data.id.TenantId;

public interface TenantProfileProvider {

    TenantProfile get(TenantId tenantId);

}
