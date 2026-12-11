// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.edge.rpc.fetch;

import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.PageLink;
import tech.nodeforia.server.dao.user.UserService;

public class TenantAdminUsersEdgeEventFetcher extends BaseUsersEdgeEventFetcher {

    public TenantAdminUsersEdgeEventFetcher(UserService userService) {
        super(userService);
    }

    @Override
    protected PageData<User> findUsers(TenantId tenantId, PageLink pageLink) {
        return userService.findTenantAdmins(tenantId, pageLink);
    }
}