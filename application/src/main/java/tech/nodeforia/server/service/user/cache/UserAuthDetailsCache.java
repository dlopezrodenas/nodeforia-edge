// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.user.cache;

import tech.nodeforia.server.common.data.UserAuthDetails;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.id.UserId;

public interface UserAuthDetailsCache {

    UserAuthDetails getUserAuthDetails(TenantId tenantId, UserId userId);

}
