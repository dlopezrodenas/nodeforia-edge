// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package org.thingsboard.server.cache.user;

import org.thingsboard.server.common.data.id.TenantId;

public record UserCacheEvictEvent(TenantId tenantId, String newEmail, String oldEmail) {
}
