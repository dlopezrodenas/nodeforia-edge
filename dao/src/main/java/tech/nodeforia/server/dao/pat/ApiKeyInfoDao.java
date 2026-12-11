// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.pat;

import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.id.UserId;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.PageLink;
import tech.nodeforia.server.common.data.pat.ApiKeyInfo;
import tech.nodeforia.server.dao.Dao;

public interface ApiKeyInfoDao extends Dao<ApiKeyInfo> {

    PageData<ApiKeyInfo> findByUserId(TenantId tenantId, UserId userId, PageLink pageLink);

}
