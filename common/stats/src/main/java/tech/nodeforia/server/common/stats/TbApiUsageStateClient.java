// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.stats;

import tech.nodeforia.server.common.data.ApiUsageState;
import tech.nodeforia.server.common.data.id.TenantId;

public interface TbApiUsageStateClient {

    ApiUsageState getApiUsageState(TenantId tenantId);

}
