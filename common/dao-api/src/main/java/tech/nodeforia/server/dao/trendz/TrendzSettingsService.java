// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.trendz;

import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.trendz.TrendzSettings;

public interface TrendzSettingsService {

    void saveTrendzSettings(TenantId tenantId, TrendzSettings settings);

    TrendzSettings findTrendzSettings(TenantId tenantId);

    void deleteTrendzSettings(TenantId tenantId);

}
