// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao;

import tech.nodeforia.server.common.data.EntityInfo;
import tech.nodeforia.server.common.data.id.HasId;
import tech.nodeforia.server.common.data.id.TenantId;

import java.util.List;

public interface ResourceContainerDao<T extends HasId<?>> {

    List<EntityInfo> findByTenantIdAndResource(TenantId tenantId, String reference, int limit);

    List<EntityInfo> findByResource(String reference, int limit);

}
