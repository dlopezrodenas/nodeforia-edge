// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.cache.customer;

import tech.nodeforia.server.common.data.id.TenantId;

public record CustomerCacheEvictEvent(TenantId tenantId, String newTitle, String oldTitle) {
}
