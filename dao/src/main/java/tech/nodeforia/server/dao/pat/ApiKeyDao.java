// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.pat;

import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.id.UserId;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.PageLink;
import tech.nodeforia.server.common.data.pat.ApiKey;
import tech.nodeforia.server.dao.Dao;

import java.util.List;
import java.util.Set;

public interface ApiKeyDao extends Dao<ApiKey> {

    ApiKey findByValue(String value);

    PageData<ApiKey> findByTenantId(TenantId tenantId, PageLink pageLink);

    List<ApiKey> findByTenantIdAndUserId(TenantId tenantId, UserId userId);

    Set<String> deleteByTenantId(TenantId tenantId);

    Set<String> deleteByUserId(TenantId tenantId, UserId userId);

    int deleteAllByExpirationTimeBefore(long ts);

}
