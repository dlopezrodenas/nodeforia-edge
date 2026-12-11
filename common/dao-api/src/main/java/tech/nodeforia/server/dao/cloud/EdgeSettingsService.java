// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.cloud;

import com.google.common.util.concurrent.ListenableFuture;
import tech.nodeforia.server.common.data.edge.EdgeSettings;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.kv.AttributesSaveResult;

public interface EdgeSettingsService {

    EdgeSettings findEdgeSettings();

    ListenableFuture<AttributesSaveResult> saveEdgeSettings(TenantId tenantId, EdgeSettings edgeSettings);

}
