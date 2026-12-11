// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.resource;

import com.google.common.util.concurrent.FluentFuture;
import tech.nodeforia.server.common.data.TbResourceDataInfo;
import tech.nodeforia.server.common.data.id.TbResourceId;
import tech.nodeforia.server.common.data.id.TenantId;

public interface TbResourceDataCache {

    FluentFuture<TbResourceDataInfo> getResourceDataInfoAsync(TenantId tenantId, TbResourceId resourceId);

    void evictResourceData(TenantId tenantId, TbResourceId resourceId);
}
