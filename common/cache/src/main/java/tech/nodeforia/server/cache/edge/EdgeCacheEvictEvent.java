// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.cache.edge;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import tech.nodeforia.server.common.data.id.TenantId;

@Data
@RequiredArgsConstructor
public class EdgeCacheEvictEvent {

    private final TenantId tenantId;
    private final String newName;
    private final String oldName;

}
